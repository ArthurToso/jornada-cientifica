# ADR-002 — Integração do RPG Paper Maker via iframe

- **Status:** substituído pelo [ADR-017](ADR-017-video-narrativo-substitui-o-jogo.md) em
  23/11/2026: o jogo não vai existir, e a missão virou um trecho do vídeo narrativo.
  O texto abaixo fica como registro do spike.
- **Data:** 2026-09-02
- **Contexto do risco:** P10 — spike bloqueante. Se o motor não pudesse ser embutido
  e não pudesse conversar com a plataforma, a escolha do motor cairia.

---

## 1. Decisão

**O RPG Paper Maker serve.** A exportação para web é uma pasta estática, carrega dentro
de `<iframe>` mesmo em outra origem, e a comunicação nos dois sentidos por `postMessage`
funciona. O motor tem um ponto de extensão oficial (plugin + comando de evento) onde dá
para disparar a mensagem no fim da missão.

**A ressalva é desempenho, não integração.** Só o motor — sem nenhum dado de projeto —
leva de 0,58 s a 9,06 s para carregar, dependendo da rede. Em conexão ruim isso já
estoura o RNF04 (5 s) sozinho. Ver seção 3.e.

---

## 2. O que a exportação web produz

Verificado lendo o código do editor
(`src/editor/components/dialogs/DialogDeploy.tsx`, branch `develop`), não a interface.

No editor: menu **File → Deploy…** (o item fica junto de *Save*, *Save all*,
*Export project*, *Close*). O diálogo oferece:

- tipo de exportação: **Desktop application** (Windows / Linux / macOS) ou **Web**;
- caixa **Protect data**, marcada por padrão;
- número de versão *major* e *minor*.

A pasta de saída se chama `{NomeDoProjeto}-{major}.{minor}-Browser` e tem esta forma:

```
MinhaFase-1.0-Browser/
├── index.html                  ← ponto de entrada; é o único arquivo na raiz
├── .protect                    ← só existe se "Protect data" estiver marcado
└── build/
    ├── system.json, scripts.json, pictures.json, songs.json, variables.json, ...
    ├── Maps/                   ← um diretório por mapa
    ├── Plugins/<NomeDoPlugin>/{code.js, details.json}
    ├── Scripts/                ← o MOTOR: 302 arquivos .js (módulos ES), 3,5 MB
    │   ├── main.js, index.js
    │   ├── Common/, Core/, Data/, EventCommand/, Graphic/, Manager/, Model/, Scene/
    │   └── Libs/three.module.min.js (365 KB), howler.min.js (36 KB)
    └── Styles/fonts.css        ← gerado a partir das fontes do projeto
```

Três detalhes que não são óbvios e que importam para nós:

1. **`main.js`, `preload.js` e `package.json` só são copiados na exportação *desktop*.**
   São o empacotamento Electron. A exportação web não os tem — é HTML estático puro.
2. **`Protect data` muda o formato dos assets.** Com a caixa marcada, imagens, músicas,
   vídeos e fontes viram **base64 embutido dentro dos próprios `.json`**, e as pastas
   `Images/`, `Songs/` e `Shapes/` são *removidas* da saída. O motor detecta isso pelo
   arquivo `.protect` e roda `atob()` no conteúdo antes do `JSON.parse`
   (`Common/IO.ts`, método `parseFileJSON`). Isso protege o conteúdo, mas engorda os JSON
   e impede o navegador de cachear imagem por imagem.
3. **Tudo é lido com `fetch()` em caminho relativo** a partir de `./build/`
   (`Common/IO.ts` → `IO.openFile`). Não há acesso a disco, não há `require('fs')`.
   É isso que torna o embutimento viável.

---

## 3. Resultados dos testes

Chrome 152 headless, dirigido por CDP. Plataforma servida em uma porta, jogo em outra —
**origens diferentes de propósito**, que é o cenário real. Harness descartável (servidor
estático sem dependência + driver CDP em Node), fora do repositório.

### a. O jogo carrega no iframe? — **Sim, com duas condições**

Nenhum erro de CORS e nenhum caminho de asset quebrado. O ponto que confunde: o jogo
buscar os próprios arquivos **não** é requisição cross-origin. O `fetch` sai de dentro do
iframe, cuja origem é a do próprio jogo. A plataforma estar em outro domínio não entra
na conta.

As duas condições, ambas testadas e confirmadas:

| cenário | resultado |
|---|---|
| servido por HTTP, iframe sem `sandbox` | **funciona** |
| servido por HTTP, `sandbox="allow-scripts allow-same-origin"` | **funciona** |
| servido por HTTP, `sandbox="allow-scripts"` (sozinho) | **quebra** |
| aberto em `file://` | **quebra** |

Os dois casos que quebram falham pelo mesmo motivo, com a mesma mensagem: a página fica
com origem opaca (`origin 'null'`) e o navegador recusa carregar os próprios módulos:

```
Access to script at '.../build/Scripts/main.js' from origin 'null'
has been blocked by CORS policy
```

Consequência prática: **a exportação precisa ser servida por HTTP** (não dá para abrir o
`index.html` no disco para testar), e se usarmos `sandbox`, `allow-same-origin` é
obrigatório junto de `allow-scripts`.

### b. O jogo consegue falar com a plataforma? — **Sim**

`window.parent.postMessage(...)` de dentro do iframe chega na plataforma. Confirmado tanto
no stub quanto rodando o **motor real**: um módulo dentro do iframe do motor conseguiu
mandar a medição para a página hospedeira.

### c. A plataforma consegue falar com o jogo? — **Sim**

`iframe.contentWindow.postMessage(...)` chega. No teste a plataforma mandou o contexto da
etapa e o jogo devolveu a confirmação no milissegundo seguinte (t=88 ms → t=89 ms).

Sequência completa observada, ponta a ponta:

```
  21 ms  iframe.src definido
  61 ms  iframe disparou load
  88 ms  ← JOGO_PRONTO            (jogo avisa que carregou)
  88 ms  → INICIAR_MISSAO         (plataforma manda idEtapa + nome do aluno)
  89 ms  ← CONTEXTO_ACEITO        (jogo confirma)
 400 ms  ← MISSAO_CONCLUIDA       (idEtapa, pontuação, contexto de volta)
```

**Teste negativo, igualmente importante:** com a plataforma configurada esperando outra
origem, as mensagens do jogo foram descartadas em vez de aceitas. A validação de
`event.origin` é o que impede uma página embutida qualquer de forjar "missão concluída".

### d. Onde disparar o `postMessage` no fim da missão? — **Dois pontos, ambos oficiais**

Verificado no código do motor (`Game-Scripts`, branch `develop`):

**Opção 1 — comando de evento `Script`** (`src/EventCommand/Script.ts`). Aceita JavaScript
digitado direto no editor. Roda via `Interpreter.evaluate`, que monta um
`new Function(...)` — ou seja, executa no escopo global, então `window` está acessível.
Serve para um disparo pontual, mas não serve para *escutar* a plataforma: cada execução é
independente.

**Opção 2 — plugin (recomendada).** Um plugin é uma pasta
`build/Plugins/JornadaCientifica/` com `code.js` e `details.json`. O motor carrega os
plugins em `Main.initialize()`, **antes da tela de título** (`Manager.Plugins.load()` é a
segunda linha do boot). Isso resolve o problema de ordem: o
`addEventListener('message', ...)` já está instalado quando a plataforma manda a primeira
mensagem, então nada se perde.

O plugin registra um comando com `Manager.Plugins.registerCommand(...)`, e esse comando
fica disponível no editor como o comando de evento **Plugin**, que pode ser colocado no
fim da missão sem escrever código.

Este é o `code.js` que foi testado e funcionou:

```js
/*
 * Plugin "JornadaCientifica" — ponte entre a missão e a plataforma.
 *
 * O motor lê este arquivo em Manager.Plugins.load() e executa com new Function(...).
 * Ou seja: NÃO é um módulo ES — não use import/export aqui. Em compensação `window`
 * está acessível, porque a função criada roda no escopo global.
 */

const NOME_PLUGIN = 'JornadaCientifica';

// Nunca '*' aqui: com '*' qualquer site que embutisse o jogo receberia a conclusão
// da missão. Em produção isto vem de um parâmetro do plugin e aponta para o
// domínio da plataforma.
const ORIGEM_PLATAFORMA = 'https://jornada.exemplo.br';

let contextoDaMissao = null;

// Plataforma -> jogo. Instalado no boot, antes da tela de título.
window.addEventListener('message', function (evento) {
  if (evento.origin !== ORIGEM_PLATAFORMA) {
    return;
  }
  if (evento.data && evento.data.tipo === 'INICIAR_MISSAO') {
    contextoDaMissao = evento.data;
    window.parent.postMessage(
      { tipo: 'CONTEXTO_ACEITO', idEtapa: contextoDaMissao.idEtapa },
      ORIGEM_PLATAFORMA
    );
  }
});

// Jogo -> plataforma, no fim da missão. Chamado pelo comando de evento "Plugin".
Manager.Plugins.registerCommand(NOME_PLUGIN, 'ConcluirMissao', function (idEtapa, pontuacao) {
  window.parent.postMessage(
    { tipo: 'MISSAO_CONCLUIDA', idEtapa: idEtapa, pontuacao: pontuacao },
    ORIGEM_PLATAFORMA
  );
});

// Avisa que já está pronto para receber o contexto.
window.parent.postMessage({ tipo: 'JOGO_PRONTO', plugin: NOME_PLUGIN }, ORIGEM_PLATAFORMA);
```

E o lado da plataforma (o que entra no componente `Missao` do Angular):

```ts
// A origem esperada é fixa e conferida em toda mensagem. Sem esta checagem,
// qualquer coisa embutida na página poderia forjar a conclusão da missão.
window.addEventListener('message', (evento: MessageEvent) => {
  if (evento.origin !== ORIGEM_DO_JOGO) {
    return;
  }
  if (evento.data?.tipo === 'JOGO_PRONTO') {
    this.iframe.nativeElement.contentWindow.postMessage(
      { tipo: 'INICIAR_MISSAO', idEtapa: this.etapa().id },
      ORIGEM_DO_JOGO
    );
  }
  if (evento.data?.tipo === 'MISSAO_CONCLUIDA') {
    // ...avisa o backend
  }
});
```

### e. Quanto tempo leva para carregar? — **Aqui está o problema**

Medição do **motor real** (os 302 módulos publicados em `Game-Scripts-Build`), servidos
por HTTP com latência emulada pelo Chrome. O tempo é do `iframe.src` até o grafo de
módulos estar baixado, parseado e avaliado.

| rede | HTTP/1.1 | HTTP/2 | RNF04 (5 s) |
|---|---|---|---|
| localhost, 0 ms | 0,58 s | 0,78 s | ✅ |
| 20 ms RTT / 20 Mbps | 2,68 s | 1,40 s | ✅ |
| 40 ms RTT / 10 Mbps | 4,20 s | 2,72 s | ⚠️ no limite |
| 100 ms RTT / 4 Mbps | 9,06 s | 6,61 s | ❌ estoura |

São **248 requisições de script** e ~2,2 MB, sempre — o motor não é empacotado em um
bundle único, cada classe é um arquivo `.js` separado. Em HTTP/1.1 o navegador só abre 6
conexões por origem, então a latência é paga em fila; é por isso que o HTTP/2 melhora
tanto (multiplexa tudo em uma conexão só).

**Estes números são um piso, não uma estimativa.** Foram medidos sem nenhum dado de
projeto: sem mapas, sem imagens, sem áudio, sem tela de título renderizada. Um jogo de
verdade só soma a isso — ainda mais com `Protect data` ligado, que joga os assets em
base64 dentro dos JSON.

---

## 4. Consequências

1. **A exportação tem que ser servida por HTTP/2**, não HTTP/1.1. Não é otimização: é a
   diferença entre 4,2 s e 2,7 s numa rede mediana.
2. **Servir a exportação da nossa própria infraestrutura**, em uma origem que a gente
   controla. Isso mantém o `postMessage` com origem fixa e evita depender de header de
   terceiro (`X-Frame-Options` de um host externo bloquearia o iframe).
3. **Toda mensagem recebida é conferida por `event.origin`**, nos dois lados. Nenhum `'*'`.
4. **A conclusão da missão vinda do jogo é um sinal, não uma autoridade.** O `postMessage`
   sai de código que roda no navegador do aluno — é editável pelo próprio aluno. Ele pode
   liberar a etapa como "missão feita", mas **não pode conceder XP nem aprovar etapa**:
   isso continua vindo da avaliação humana, como manda a regra de domínio 2 do CLAUDE.md.
5. **`Protect data` fica desligado**, a não ser que apareça um motivo forte. Com ele
   ligado, os assets entram em base64 nos JSON e o navegador perde o cache por arquivo.
6. **A tela `Missao` continua permitindo avançar sem concluir a missão** enquanto isso não
   estiver em produção, para não travar o aluno — como já está hoje no componente.

---

## 5. Alternativas descartadas

- **Trocar o motor de jogo.** Não se justifica: a integração funciona. O custo de carga é
  do formato da exportação (não empacotada), não do motor ser inadequado.
- **Embutir o jogo na mesma origem da plataforma, sem iframe.** O motor mexe em `window`,
  em canvas com id fixo (`hud`, `three-d`, `rendering`) e captura teclado globalmente.
  Ia colidir com o Angular. O iframe é justamente o isolamento que queremos.
- **`sandbox="allow-scripts"` sem `allow-same-origin`.** Testado: quebra o jogo. Não é uma
  escolha, é uma impossibilidade.

---

## 6. Ressalva aberta e o que falta verificar

O spike responde a pergunta bloqueante ("dá para integrar?") com **sim**. Ele **não**
fecha o RNF04.

### Não verificado — e como você confirma

Eu **não executei o editor RPG Paper Maker** (é desktop, proprietário, precisa de
interface gráfica). Tudo sobre a exportação veio da leitura do código-fonte do editor e do
motor, e a medição usou o build oficial do motor publicado em `Game-Scripts-Build` — que é
exatamente o que o editor copia para `build/Scripts`. O que isso deixa em aberto:

1. **O tempo de carga com um projeto de verdade.** O maior número que falta.
   *Como confirmar:* exporte a Fase 1 pelo editor (File → Deploy… → Web), sirva a pasta
   por HTTP e meça do `iframe.src` até a tela de título aparecer.
2. **Se a exportação web ainda chama `window.ipcRenderer`.** No motor, `Platform.js` tem
   uma constante `IS_DESKTOP`, e o editor só sobrescreve esse arquivo na exportação
   *desktop*. O build que eu medi vem com `IS_DESKTOP = true`; o arquivo que o editor
   embarca de fato na versão web é gerado em pasta que não está no repositório, então
   **não consegui verificar qual valor sai lá**. Se sair `true`, funções como
   `setWindowTitle` e `setWindowSize` vão chamar `window.ipcRenderer`, que não existe no
   navegador.
   *Como confirmar:* na exportação web, abra `build/Scripts/Common/Platform.js` e procure
   `Platform.IS_DESKTOP`. Tem que ser `false`. Se for `true`, abra o console do jogo e veja
   se aparece erro de `ipcRenderer`.
3. **Se o teclado funciona com o jogo dentro do iframe.** O motor escuta teclado no
   `window` dele; o iframe precisa estar focado. Não testado — o teste foi automatizado,
   sem entrada de teclado real.
   *Como confirmar:* abra o jogo embutido e tente andar com as setas sem clicar antes
   dentro do quadro.
4. **Se um plugin escrito por nós é aceito na exportação.** Registrar o plugin no editor é
   passo de interface que eu não vi.
   *Como confirmar:* crie o plugin, exporte, e confira se ele aparece em
   `build/scripts.json` na lista `plugins` com `"checked": true`.

Cada medição da tabela da seção 3.e é de uma execução só, numa máquina só, com rede
emulada. Servem para decidir, não para publicar como benchmark.

### Próximo passo

Exportar a Fase 1 de verdade e refazer a medição do item (e). Se ficar acima de 5 s na
rede alvo, as saídas em ordem de preferência são: HTTP/2 com compressão, tela de
"carregando" que começa antes do jogo, e — se não bastar — empacotar os 248 módulos em um
bundle único.
