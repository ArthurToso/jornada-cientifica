# Design — Jornada Científica

Contrato visual do frontend. Toda tela nova, e toda tela já feita que for tocada,
segue este documento. Ele responde **como** a interface deve parecer e se comportar;
o **porquê** de cada cor (fundamentação bibliográfica) fica no
[ADR-008](decisoes/ADR-008-identidade-visual.md) (JC0078).

- **Referência visual:** canvas "Jornada Científica — Identidade Visual" no Claude Design,
  páginas *Acesso*, *Aluno* e *Professor* (17 telas, cada uma com seletor de tema).
  A página *Direções* guarda as alternativas descartadas.
- **Issues:** JC0078 (identidade visual e paleta semântica), JC0071 (consistência visual).
- **Em caso de conflito:** este documento vale mais que o canvas, e o canvas vale mais que
  os protótipos antigos do Figma (`docs/prototipos/`), que não serão atualizados.

---

## 1. Princípios

1. **Espaço como tema.** A jornada acontece no espaço: céu estrelado no modo escuro, céu
   diurno com sol no modo claro. O tema está no fundo e nos detalhes, nunca no texto.
2. **Cor é função, não enfeite.** Cada cor tem um papel fixo (seção 4). Uma cor nunca é
   usada fora do papel dela, mesmo que "combine".
3. **Leitura em primeiro lugar.** Onde o aluno escreve ou o professor lê para avaliar, o
   fundo é uma folha clara e o fundo espacial se acalma. A gamificação não compete com
   o texto.
4. **Dois temas, um só conjunto de tokens.** Nenhum componente conhece "escuro" ou
   "claro": ele usa tokens por função, e o tema troca os valores.
5. **Desktop apenas** (RNF12): largura mínima de 1280 px, referência de desenho 1440 px.

---

## 2. Temas

| | Modo escuro (padrão) | Modo claro |
|---|---|---|
| Ideia | Espaço profundo | Céu diurno |
| Fundo | `#050A1C` com estrelas, nebulosas (turquesa, azul, roxa), planeta azul com anel | Gradiente azul-gelo → creme, poeira de estrelas azul e dourada, **sol** com órbitas |
| Painéis | Azul-marinho translúcido | Branco |
| Menu lateral | Azul um pouco mais claro que o fundo, translúcido, borda turquesa sutil | Branco translúcido, borda azul-clara |

**Seletor de tema:** par de botões sol/lua no topo, à esquerda do sino de notificações.
O modo ativo fica preenchido: lua em azul `#1D4ED8` no escuro, sol em amarelo
`#FACC15` no claro. Os dois são `<button>` com `aria-pressed` e `aria-label`
("Modo claro", "Modo escuro").

**Implementação:** um atributo `data-tema="escuro|claro"` no `<html>`, e dois blocos de
custom properties em `_tokens.scss` (`:root[data-tema='escuro']` e
`:root[data-tema='claro']`). Trocar o tema é trocar o atributo — nenhum componente
muda.

**Preferência (decidido em 24/09/2026):**

- Fica **só no `localStorage` do navegador**, na chave `jc-tema`, com valor `escuro` ou
  `claro`. Não vai para o backend nem para o perfil do usuário.
- **Começa sempre no modo escuro.** Chave ausente ou com valor desconhecido vale
  `escuro`. O `prefers-color-scheme` do sistema operacional é ignorado.
- A preferência é do navegador, não da pessoa: vale também no login e no cadastro, continua
  depois de sair da conta, e não acompanha o usuário em outro computador.
- Se o `localStorage` não estiver disponível (navegação privada, armazenamento bloqueado),
  a leitura e a escrita ficam em `try/catch`: a tela abre no escuro e o seletor continua
  trocando o tema durante a sessão, só sem lembrar depois.

---

## 3. Tokens

Os tokens de hoje (`--jc-azul-900`, `--jc-xp`…) têm nome de cor. Eles passam a ter
**nome de função**, como pede a JC0078. Os tokens por nome de cor podem continuar existindo
só como a escala de onde os de função tiram o valor. **Nenhuma cor hexadecimal fora de
`_tokens.scss`.**

### 3.1 Tokens que mudam com o tema

| Token | Uso | Escuro | Claro |
|---|---|---|---|
| `--jc-fundo` | Fundo da página | `#050A1C` | `linear-gradient(160deg, #F4F8FF, #E8F1FF 45%, #FFF3DC)` |
| `--jc-texto` | Títulos, texto principal | `#FFFFFF` | `#0B1533` |
| `--jc-texto-secundario` | Corpo de texto, descrições | `#C7D3F2` | `#334155` |
| `--jc-texto-suave` | Metadados, datas, rótulos de apoio | `#A9B8DD` | `#475569` |
| `--jc-destaque` | Rótulo em caixa alta, link de voltar, "fase atual" | `#5EEAD4` | `#0F766E` |
| `--jc-link` | Links no meio do texto | `#93C5FD` | `#1D4ED8` |
| `--jc-painel` | Fundo de card | `rgba(17,29,64,0.9)` | `#FFFFFF` |
| `--jc-painel-borda` | Borda de card | `#22346A` | `#D6E2F3` |
| `--jc-painel-sombra` | Sombra de card | `none` | `0 2px 10px rgba(15,23,42,0.06)` |
| `--jc-painel-fraco` | Card bloqueado | `rgba(10,18,44,0.78)` | `rgba(255,255,255,0.65)` |
| `--jc-painel-fraco-borda` | Borda tracejada do bloqueado | `#2A3D73` | `#CBD5E1` |
| `--jc-lateral` | Fundo do menu lateral | `rgba(18,32,74,0.78)` | `rgba(255,255,255,0.8)` |
| `--jc-lateral-borda` | Borda direita do menu | `rgba(94,234,212,0.18)` | `#D6E2F3` |
| `--jc-menu-texto` | Item de menu inativo | `#C7D3F2` | `#334155` |
| `--jc-menu-ativo-brilho` | Brilho do item de menu ativo | `0 0 18px rgba(29,78,216,0.55)` | `0 6px 16px rgba(29,78,216,0.3)` |
| `--jc-perfil` / `-borda` | Card de perfil no menu | `rgba(10,22,51,0.75)` / `#22346A` | `#F1F6FF` / `#D6E2F3` |
| `--jc-barra-xp-fundo` | Trilho da barra de XP | `#22346A` | `#DCE6F7` |
| `--jc-chip` | Fundo de chip, item de lista, linha de anexo | `#1B2A55` | `#EEF2FA` |
| `--jc-chip-texto` | Texto do chip | `#C7D3F2` | `#475569` |
| `--jc-linha` | Divisores, linha da trilha | `#22346A` | `#E2E8F0` |
| `--jc-campo` | Fundo de input | `#0B1532` | `#FFFFFF` |
| `--jc-campo-borda` | Borda de input | `#3B4F86` | `#CBD5E1` |
| `--jc-campo-texto` | Texto digitado | `#FFFFFF` | `#0B1533` |
| `--jc-campo-placeholder` | Placeholder | `#8391B5` | `#64748B` |
| `--jc-folha` | Superfície de leitura/escrita (seção 7) | `#E9EEF8` | `#FFFFFF` |
| `--jc-folha-texto` | Texto sobre a folha | `#1E293B` | `#1E293B` |
| `--jc-folha-suave` | Placeholder e citação sobre a folha | `#475569` | `#475569` |
| `--jc-folha-borda` | Borda da folha | `rgba(94,234,212,0.55)` | `#CBD5E1` |
| `--jc-folha-brilho` | Brilho da folha | `0 0 28px rgba(94,234,212,0.18)` | `none` |
| `--jc-folha-barra` | Barra de ferramentas do editor | `#13224A` | `#F5F7FC` |
| `--jc-folha-barra-texto` | Ícones da barra do editor | `#C7D3F2` | `#334155` |
| `--jc-folha-barra-linha` | Divisória entre a barra e a área de digitação | `rgba(94,234,212,0.35)` | `#E2E8F0` |
| `--jc-sucesso-fundo` / `-texto` | Selo e aviso de aprovado | `rgba(22,163,74,0.2)` / `#86EFAC` | `#DCFCE7` / `#14532D` |
| `--jc-alerta-fundo` / `-texto` | Selo e aviso de revisão, espera longa | `rgba(217,119,6,0.18)` / `#FCD34D` | `#FEF3C7` / `#78350F` |
| `--jc-erro-fundo` / `-texto` | Mensagem de erro, ação destrutiva em texto | `rgba(220,38,38,0.18)` / `#FCA5A5` | `#FEE2E2` / `#991B1B` |
| `--jc-info-fundo` / `-texto` | Aviso informativo, "em análise", área de upload | `rgba(29,78,216,0.22)` / `#BFDBFE` | `#EAF1FF` / `#1E3A8A` |
| `--jc-botao-sec-borda` / `-texto` / `-fundo` | Botão secundário | `#3B4F86` / `#93C5FD` / `transparent` | `#BFD0EA` / `#1D4ED8` / `#FFFFFF` |
| `--jc-bloqueio-fundo` / `-texto` | Círculo de passo futuro, cadeado | `#1B2A55` / `#A9B8DD` | `#E2E8F0` / `#475569` |
| `--jc-trilha-feita` / `-futura` | Caminho do mapa | `#5EEAD4` / `#5B6FA8` | `#0D9488` / `#94A3B8` |
| `--jc-xp-texto` | Número de XP fora da pílula | `#FDE047` | `#854D0E` |
| `--jc-borda-no` | Aro do selinho da medalha no mapa | `#050A1C` | `#FFFFFF` |
| `--jc-especial-rotulo` | Rótulo da última fase no mapa | `#DDD6FE` | `#5B21B6` |
| `--jc-veu` | Fundo atrás de modal | `rgba(3,6,18,0.72)` | `rgba(11,21,51,0.45)` |
| `--jc-palco-fundo` | Fundo atrás do vídeo da missão (sempre escuro, como uma tela de cinema) | `#02050F` | `#0B1533` |

### 3.2 Tokens fixos (iguais nos dois temas)

| Token | Valor | Papel |
|---|---|---|
| `--jc-acao` | `#FB923C` | Botão principal. Texto **sempre** `#0B1533`, sombra inferior `#C2410C` |
| `--jc-acao-texto` | `#0B1533` | |
| `--jc-acao-sombra` | `#C2410C` | `box-shadow: 0 4px 0` (efeito de botão de jogo) |
| `--jc-recompensa` | `#FACC15` | Pílula de XP, barra de nível, sol ativo. Texto `#422006` |
| `--jc-recompensa-texto` | `#422006` | |
| `--jc-especial` | `#7C3AED` | Emblemas, Fase 5, recompensas raras |
| `--jc-especial-profundo` | `#2E1065` | Card da Fase 5 (texto `#FFFFFF` / `#DDD6FE`) |
| `--jc-especial-borda` | `#6D28D9` | |
| `--jc-primaria` | `#1D4ED8` | Item de menu ativo, número da fase atual, aba ativa, botão ativo da barra do editor |
| `--jc-atual` | `#14B8A6` | Borda do card da fase atual, "você está aqui", área de upload |
| `--jc-atual-forte` | `#0F766E` | Selo "Você está aqui", "Vigente" (texto branco) |
| `--jc-sucesso` | `#16A34A` | Círculo de concluído com ícone branco (**só ícone**, 3,3:1) |
| `--jc-erro` | `#DC2626` | Botão destrutivo confirmado no modal, borda de arquivo com erro |
| `--jc-alerta-borda` | `#D97706` | Borda tracejada de revisão |
| `--jc-texto-sobre-cor` | `#FFFFFF` | Texto sobre `--jc-primaria`, `--jc-especial`, `--jc-atual-forte` e `--jc-erro` |
| `--jc-atual-brilho` | `0 0 24px rgba(20,184,166,0.25)` | Brilho do card destacado (fase atual) |
| `--jc-texto-sobre-atual` | `#0B1533` | Ícone sobre o turquesa `--jc-atual` (círculo da área de upload) |
| `--jc-medalha-atual-brilho` | `0 0 0 6px rgba(94,234,212,0.35), 0 0 40px 8px rgba(94,234,212,0.4)` | Medalha da fase atual no mapa |
| `--jc-circulo-feito-anel` / `--jc-circulo-atual-anel` | `0 0 0 5px` verde 25% / turquesa 30% | Aros dos círculos dos cards da trilha |
| `--jc-especial-brilho` | `0 0 36px 6px rgba(124,58,237,0.4)` | Última fase: medalha no mapa e card |
| `--jc-recompensa-aura` | `radial-gradient` amarelo 45% → 0 | Aura atrás da medalha da fase concluída |
| `--jc-atual-sombra` | `rgba(94,234,212,0.45)` | `drop-shadow` da medalha na introdução da fase |
| `--jc-palco-brilho` / `--jc-palco-texto` | anel turquesa / `#C7D3F2` | Brilho em volta do vídeo da missão e texto do aviso de erro sobre o palco escuro, iguais nos dois temas (ADR-017) |
| `--jc-palco-rotulo` / `--jc-palco-trilho` | `#5EEAD4` / `#22346A` | Monitor da missão (JC0132): rótulo "Transmissão da nave" e "Fim do capítulo", anel de foco dentro do monitor; trilho da barra de progresso e borda do botão secundário sobre o palco. O `--jc-destaque` do claro (`#0F766E`) quase some sobre o palco, por isso o rótulo tem token próprio |
| `--jc-palco-faixa` / `--jc-palco-veu` | marinho 92% / quase preto 78% | Pílula "Assistir à missão" sobre a capa; véu sobre o último quadro no fim do trecho |
| `--jc-recompensa-brilho` | `0 0 12px rgba(250,204,21,0.5)` | Brilho da barra de nível |
| `--jc-especial-sombra` | `rgba(124,58,237,0.5)` | `drop-shadow` da medalha conquistada |
| `--jc-especial-anel` / `--jc-especial-texto-suave` | `#4C1D95` / `#DDD6FE` | Aro e texto de apoio no card roxo profundo |
| `--jc-atual-anel` | `0 0 0 4px rgba(94,234,212,0.35), 0 0 18px rgba(94,234,212,0.45)` | Anel do passo atual (stepper) e da fase atual no mapa |
| `--jc-disco-casco` / `-cupula` / `-contorno` | `#C7D3F2` / `#DBEAFE` / `#0B1533` | Sino com cara de disco voador (JC0101, desenho C1 desde a JC0102): borda do sino (casco), corpo de cúpula de vidro e traço do desenho |
| `--jc-disco-alien` | `#5EEAD4` | Alien da cúpula e puxador do sino. Turquesa, e não verde, porque verde é "aprovado" |
| `--jc-disco-luz` / `-luz-acesa` | `#FACC15` / `#FB923C` | Luzes da borda; piscam entre as duas enquanto houver não lidas |
| `--jc-disco-badalo` | `#FACC15` | Badalo do sino |
| `--jc-disco-radar` / `-radar-brilho` | `#FB923C` / `radial-gradient` turquesa 55% → 0 | Anéis de radar (laranja como a pastilha: os dois dizem "chegou novidade") e brilho atrás do sino |

Em `_tokens.scss`, os valores acima saem de uma **escala por nome de cor**
(`--jc-escala-laranja-400`…), que nenhum componente usa direto. O bloco do modo escuro
vale também para o `:root` sem atributo: antes de o JavaScript aplicar o tema, a tela
já nasce escura.

### 3.3 Tipografia

| Token | Valor |
|---|---|
| `--jc-fonte` | `'Nunito', system-ui, sans-serif` — toda a interface |
| `--jc-fonte-leitura` | `'Literata', Georgia, serif` — texto longo (seção 7) |

Pesos da Nunito: 400, 600, 700, 800, 900. Literata: 400, 400 itálico, 700.
Os tokens de peso seguem esses valores: `--jc-peso-normal` 400, `-medio` 600, `-semi`
700, `-forte` 800, `-titulo` 900.
As duas vêm do Google Fonts, como a Poppins hoje (troca o `<link>` do `index.html`).
**A Poppins sai.**

| Uso | Tamanho | Peso |
|---|---|---|
| H1 do dashboard ("Minha jornada") | 44 px | 900 |
| H1 das demais telas | 38 px (`--jc-texto-2xl`) | 900 |
| Título de card | 18–24 px | 900 |
| Corpo | 15–16 px, altura 1.6 | 400 |
| Texto de leitura (Literata) | 16–17 px, altura 1.75 | 400 |
| Metadados, datas | 13 px | 400–700 |
| Rótulo em caixa alta | 12–13 px, `letter-spacing: 0.1em` | 800 |
| Botão | 15–16 px | 800–900 |

### 3.4 Espaço, raio, sombra

- **Espaçamento:** escala de 4 px (a atual `--jc-esp-1` a `--jc-esp-7` continua). Gap entre
  cards 24 px; padding de card 24–28 px; padding da área de conteúdo `32px 56px 40px`.
- **Raio:** campo 12 px · botão 14 px · card 20 px · painel grande 24 px · pílula 999 px.
- **Sombra:** no escuro, profundidade vem de **brilho** (glow turquesa, azul ou roxo),
  não de sombra preta. No claro, sombra suave `0 2px 10px rgba(15,23,42,0.06)`.

---

## 4. Cor por função

| Função | Cor | Onde aparece | Nunca |
|---|---|---|---|
| **Ação principal** | Laranja `--jc-acao` | Um botão principal por área: Continuar, Enviar versão, Entrar, Aprovar, Salvar | Em aviso, selo ou decoração |
| **Posição atual / foco** | Turquesa `--jc-atual` | Fase atual, passo atual, "você está aqui", foco de teclado | Para indicar sucesso |
| **Sucesso / aprovado** | Verde | Selo "Aprovado", fase concluída, arquivo enviado | Em botão |
| **Alerta / revisão** | Âmbar, **sempre com ícone e borda tracejada** | "Revisão necessária", espera longa na fila, aviso de que salvar substitui | Sem ícone (precisa se distinguir do laranja da ação) |
| **Recompensa** | Amarelo `--jc-recompensa` | XP, barra de nível | Em texto corrido |
| **Especial** | Roxo `--jc-especial` | Emblemas, Fase 5 | Em estado de etapa |
| **Erro / destrutivo** | Vermelho | Mensagem de erro, "Excluir", "Desmatricular" | Em qualquer outra coisa |
| **Informação** | Azul claro `--jc-info-*` | Aviso de versão, "Em análise", sessão expirada | Para ação |

**Selos de estado da etapa** (`jc-badge-estado`), um para cada `EstadoEtapa`:

| Estado | Texto | Ícone | Tokens |
|---|---|---|---|
| `NAO_INICIADA` | Não iniciada | — | `--jc-chip` |
| `EM_ANDAMENTO` | Em andamento | — | `--jc-info-*` |
| `EM_ANALISE` | Em análise | relógio | `--jc-info-*` |
| `APROVADA` | Aprovado | check | `--jc-sucesso-*` |
| `REVISAO_NECESSARIA` | Revisão necessária | alerta, borda tracejada `--jc-alerta-borda` | `--jc-alerta-*` |

---

## 5. Fundo espacial

- **Camadas (escuro):** cor de fundo → três nebulosas (radial-gradient turquesa no topo,
  azul à esquerda, roxa embaixo à direita) → faixa de via láctea → estrelas → algumas
  estrelas com brilho e uma estrela cadente → planeta azul com anel no canto inferior
  direito.
- **Camadas (claro):** gradiente → brilhos suaves → poeira de estrelas azul/dourada →
  duas órbitas finas → coroa do sol → **sol** no canto inferior direito.
- **Fundo calmo:** nas telas de trabalho, uma mancha de `--jc-fundo` cobre as
  estrelas atrás do conteúdo, e elas só aparecem nas bordas. Telas com fundo calmo:
  Introdução da fase, Tarefa de escrita, Envio de artigos, Histórico, Fila de avaliação,
  Avaliar submissão, Orientações. Dashboard, Missão, Conquistas, Resultado, Login e
  Cadastro usam o fundo cheio.
- **Implementação:** o fundo vira **uma imagem por tema** no `background` do `body`,
  não centenas de elementos no DOM, para a troca de tela ficar leve (RNF05). O menu
  lateral usa `backdrop-filter: blur(6px)`.
  - As imagens são `frontend/public/fundo-escuro.svg` e `fundo-claro.svg`, ~17 KB cada.
    Elas são **geradas** por `frontend/scripts/gerar-fundo-espacial.mjs`, que copia do
    canvas as camadas e o sorteio das estrelas (semente `20260923`, 200 estrelas).
    Conferido pixel a pixel contra o canvas: diferença média abaixo de 0,2/255. Se o
    canvas mudar, altere o script e rode de novo; não edite o SVG à mão.
  - **Exceção à regra do hexadecimal:** os SVG têm as próprias cores, porque uma
    imagem de fundo não lê custom property. Os tokens apontam para elas por
    `--jc-fundo-imagem`.
  - A imagem se prende ao rodapé (`center bottom / cover`), como no canvas, onde o
    planeta e o sol ficam sempre 300 px acima da borda de baixo.
  - **Fundo calmo:** a rota marca `data: { fundoCalmo: true }` (`app.routes.ts`), e o
    shell desenha a mancha `--jc-fundo-calmo` a partir de 250 px da esquerda e 140 px
    do topo (medidas da fila de avaliação no canvas).
- **Sem planetas extras nem luas** além do planeta (escuro) e do sol (claro).

---

## 6. Layout

- **Shell:** menu lateral de 256 px + área de conteúdo (padding `32px 56px 40px`).
- **Topo de cada tela** (`jc-cabecalho-tela`, usado pela página): à esquerda link de
  voltar (`<a routerLink>` turquesa, 14 px 700), rótulo em caixa alta, H1 (38 px, 44 px
  no dashboard com `[grande]`) e subtítulo; à direita o slot `acoes` (botões da tela),
  a pílula de XP (só aluno, mesmo signal do menu) e o seletor de tema. O cabeçalho mora
  na página, e não no shell, porque os títulos dinâmicos (fase, etapa, aluno) só a
  página conhece. Subtítulo com negrito ou data entra por projeção.
- **Voltar das telas de dentro da fase:** "Fase N · {nome}" para a introdução da fase
  (`voltar-para-fase.ts`). O histórico volta para o resultado da etapa.
- **Menu do aluno:** marca (círculo turquesa com livro + "Jornada / Científica"), card
  de perfil (`jc-avatar` de 48 px: a foto de perfil ou, sem foto, as iniciais da primeira e
  da última palavra em turquesa; nome,
  "Nível N · nome", barra de XP de 8 px com o percentual do servidor, "N XP · próximo:
  M"), Dashboard, Conquistas, Minha turma, Biblioteca, Comunidade, Configurações, Sair no
  rodapé.
- **Menu do professor:** marca, card de perfil (avatar roxo, nome, "Professor"),
  Avaliações, Orientações, Turmas, Benefícios, Biblioteca, Comunidade, Configurações, Sair.
  Sem XP. A Comunidade usa o ícone `conversa` (balão de fala) nos dois menus (JC0058).
- **Sino:** no topo de toda tela, à direita do seletor de tema, para aluno e professor
  (`jc-sino`, seção 8). JC0043.
- **Configurações:** cartões empilhados. "Sua conta" tem o nome completo em
  `jc-campo-linha` com o botão principal "Salvar nome" (liberado só quando o nome muda) e,
  abaixo de uma linha `--jc-linha`, o e-mail institucional só leitura com "não pode ser
  alterado" em `--jc-texto-suave` 13 px (RF57, RF60). Depois vêm a foto, o perfil
  acadêmico (só aluno, só o curso: a universidade da afiliação é fixa), o WhatsApp (só
  professor) e a senha. Sem campo de instituição.
- **Colunas:** conteúdo principal + coluna lateral de 300–360 px (recompensa, parecer,
  dicas, histórico). Listas de seleção do professor (fases, turmas) ficam à esquerda com
  330 px.
- **Telas sem shell** (login, cadastro, sem turma): sobre o fundo cheio, seletor de tema
  no canto superior direito. Moldura, card (460 px, raio 24), marca (círculo turquesa
  de 44 px + nome) e títulos (30 px 900) são as classes globais `.jc-acesso*`.
  - **Login:** card centralizado, com a fileira das cinco medalhas acima (96 px, sem
    espaço entre elas: as órbitas já dão a folga) e "Do título ao artigo completo, uma
    fase por vez." abaixo.
  - **Sem turma:** card de 620 px centralizado, ícone de formatura num círculo de 96 px.
  - **Cadastro:** cartão dividido, opção B do canvas (decisão de 25/09/2026, que
    substitui as duas colunas soltas com as medalhas em arco). Um cartão de até
    1120 px, raio 24, em duas metades:
    - à esquerda, 480 px em `--jc-painel-fraco` com borda à direita: a marca, "N fases
      até o artigo" (N é a quantidade que veio do banco), o subtítulo e a lista das
      fases — medalha de 56 px, "FASE N" em `--jc-destaque` caixa alta, o nome da fase
      e os nomes das etapas separados por " · ". Tudo vem de
      `GET /api/fases/apresentacao`, público (RNF14). Se a chamada falhar, a lista some,
      o título vira "Do título ao artigo completo" e o formulário segue funcionando;
    - à direita, o formulário (padding 48 × 56), com os mesmos campos de antes. No HTML
      ele vem antes das fases, para receber o Tab primeiro; o `order` do flex põe as
      fases à esquerda;
    - abaixo de 960 px o cartão empilha, formulário em cima.
    O "Apoiado por" do canvas antigo saiu: os ícones genéricos não representavam
    nenhuma instituição real.

---

## 7. Folha: onde o fundo fica claro

A **folha** (`--jc-folha`, fonte Literata) é a única superfície clara no modo escuro.

| Usa folha | Não usa folha (texto direto no card) |
|---|---|
| Editor de texto rico (Quill) | Orientação do professor na Introdução da fase |
| Produção enviada pelo aluno (resultado, histórico, avaliação) | Dicas da etapa |
| Postagem aberta da Comunidade e editor da nova postagem (JC0058) | Lista do fórum (cards com título, fase e autor) e comentários da postagem (texto curto em linha `--jc-chip`, JC0059) |
| Campo de parecer do professor | Parecer já registrado (vai em caixa de sucesso/alerta) |
| Campo de texto da orientação (professor) | Tabelas, listas, formulários curtos |

No editor, a barra de ferramentas segue o tema (`--jc-folha-barra`) e só a área de
digitação é folha. Os botões da barra são exatamente os da `TOOLBAR_ACADEMICA`; o
botão do formato já aplicado fica em `--jc-primaria`.

O título do artigo (Fase 1) usa o mesmo editor em `modo="titulo"`: barra reduzida
(`TOOLBAR_DO_TITULO`, com negrito, itálico e sub/sobrescrito), uma linha só (o Enter não
quebra) e folha sem a altura mínima de 320 px das seções. Sem os blocos de citar
fonte e de inserir figura.

A postagem da Comunidade usa o editor em `modo="postagem"` (`TOOLBAR_DA_POSTAGEM`:
negrito, itálico, listas e link, o RF62), sem citação de fonte nem figura. Com
`[maximoDePalavras]` o contador mostra palavras ("N/5.000 palavras", RF63) em vez de
caracteres, pela mesma regra de `contarPalavras` do backend (JC0061).

Na lista do fórum, a postagem fixada pelo professor (RF61) tem borda 2 px `--jc-atual`
(como o card destacado) e um selo "Fixada" em pílula `--jc-info-*`, sempre com texto.

**Onde mora no código:**

- Editor: `jc-editor-rico`. Área de digitação em Literata 17 px, altura 1,75.
- Produção enviada: `jc-producao-submissao`. Ele mesmo desenha a folha nos formatos
  de texto, Literata 16 px, altura 1,75. Quem o embrulha não põe fundo próprio. No
  artigo final (`ARTIGO_FINAL`, JC0066) desenha uma folha por seção, com o nome da
  seção acima em rótulo de caixa alta (`--jc-destaque`, 13 px 800).
- Edição final do artigo (`/aluno/fases/:faseId/etapas/:etapaId/edicao-final`, fundo
  calmo): a mesma coluna de 800 px da tarefa de escrita, um `jc-cartao` por seção
  ("Seção N" + nome) com o editor da seção (`modo="titulo"` no título, campo de texto
  nas palavras-chave) e o botão secundário pequeno "Reimportar da etapa …", que pede
  confirmação num `jc-modal`. Seção fora do limite vira um aviso de alerta acima do
  rodapé.
- Preview do artigo: usa a folha em formato A4, duas colunas em telas largas e
  tipografia Times New Roman para reproduzir a leitura de um artigo científico, com
  autoria e afiliação centralizadas. Em telas estreitas, volta a uma coluna.
- Parecer e texto da orientação: `jc-campo-texto` com `[folha]="true"`, em Literata
  16 px, altura 1,6.
- Medidas comuns: borda 1,5 px `--jc-folha-borda`, raio 14, brilho `--jc-folha-brilho`.

---

## 8. Componentes

| Componente | Regra |
|---|---|
| **Botão principal** (`jc-botao`) | Laranja, texto marinho 900, raio 14, `padding: 14px 26px`, sombra `0 4px 0 --jc-acao-sombra`. Ícone à direita (seta, enviar). Desabilitado: opacidade 0.45. O rótulo nunca quebra linha (`white-space: nowrap`, vale para todas as variantes): num rodapé com texto ao lado, quem quebra é o texto; se nem assim couber, o contêiner usa `flex-wrap` (JC0046) |
| **Botão secundário** | Borda 2 px `--jc-botao-sec-borda`, texto `--jc-botao-sec-texto` 800 |
| **Botão texto** | Sem fundo, `--jc-texto-secundario`, ícone à esquerda (voltar) |
| **Botão destrutivo** | Em lista: `jc-botao variante="destrutivo-texto"`, texto `--jc-erro-texto`, fundo `--jc-erro-fundo` no hover. No modal de confirmação: `variante="destrutivo"`, fundo `--jc-erro`, texto `--jc-texto-sobre-cor` |
| **Card** (`jc-cartao`) | `--jc-painel`, borda 1 px, raio 20. **Destacado** (`[destacado]`): borda 2 px `--jc-atual` + `--jc-atual-brilho`. **Bloqueado** (`[bloqueado]`): `--jc-painel-fraco`, borda 1,5 px tracejada `--jc-painel-fraco-borda`, sem `opacity` (apagaria o texto) |
| **Rótulo de card** | Caixa alta 12 px 800, `--jc-destaque` |
| **Campo de uma linha** (`jc-campo-linha`, `jc-campo-senha`) | Altura 48, raio 12, borda 1,5 px, ícone à esquerda opcional, texto 15 px; olho à direita na senha. Rótulo acima em 14 px 800. A caixa é a classe global `.jc-caixa-campo`, dividida pelos dois componentes. O `jc-campo-linha` aceita `ajuda` e conteúdo projetado ao lado da caixa (botão) |
| **Dicas da etapa** (`jc-dicas-etapa`) | Caixa `--jc-chip` com borda `--jc-painel-borda`, raio 12. Gatilho "Dicas para esta produção" em `--jc-link` 800, com lâmpada à esquerda e seta à direita, `aria-expanded`/`aria-controls`; o texto (`--jc-texto-secundario`) só entra no DOM aberto. Sem dicas (nulo ou em branco), não desenha nada. O texto mantém as quebras de linha que o professor digitou (`white-space: pre-line`, JC0134). Usado na tarefa de escrita e na entrega de arquivos (JC0079) |
| **Campo de texto longo** (`jc-campo-texto`) | `textarea`: rótulo acima, raio 12, sem ícone e sem altura fixa. `[folha]` para parecer e orientação (seção 7). Com vários campos na mesma tela, cada um recebe `idCampo` próprio (dicas das etapas, JC0134) |
| **Passos da etapa** (`jc-stepper`) | Dentro do próprio painel do componente (padding `16px 28px`, raio 18), para toda tela desenhar igual. Linha horizontal: círculo de 32 px com o rótulo ao lado (15 px) e, entre dois passos, uma linha que ocupa o espaço livre. Concluído: círculo `--jc-sucesso` com check, rótulo `--jc-texto-secundario`, linha sólida `--jc-trilha-feita`. Atual: círculo `--jc-primaria` com `--jc-atual-anel`, rótulo 900. Futuro: círculo `--jc-bloqueio-*`, linha tracejada `--jc-trilha-futura` |
| **Aviso** (`jc-aviso`) | `tipo` info, sucesso, alerta ou erro. Ícone de 18 px + texto de 14 px em caixa `--jc-{tipo}-fundo`, raio 12, padding `12px 16px`. O alerta leva borda tracejada `--jc-alerta-borda`. `role="alert"` no erro (anuncia na hora) e `role="status"` nos outros. `icone` troca o ícone padrão. O conteúdo entra por projeção e aceita botão |
| **Pílula de XP** | Amarela, estrela, texto `#422006` 900 |
| **Abas** (fila) | Grupo com fundo de painel (raio 14, padding 4); aba ativa azul `--jc-primaria` com texto branco 800; contador em chip, laranja (`--jc-acao`) na aba de pendentes |
| **Tabela** | Dentro de um card. Sem bordas verticais; cabeçalho caixa alta 12 px 800 `--jc-texto-suave`; linhas de 15 px com divisória em cima; linha atrasada com `--jc-alerta-fundo` e a espera em selo de alerta. Células com 8 px de espaço lateral, para caber em 1280 px sem rolar; o wrapper de rolagem leva `position: relative`, senão o rótulo `.jc-oculto` da coluna de ações escapa e estica a página (JC0046) |
| **Vazio** (`jc-vazio`) | Bloco vazio de tela ou de card: ícone de 22 px num círculo de 48 px (`--jc-chip`; `[positivo]` em `--jc-sucesso-*`), título 800 e texto de apoio por projeção. Frases curtas dentro de listas continuam texto |
| **Lista de seleção do professor** (turmas, orientações) | Coluna de 330 px. Item empilhado (código ou número, nome 15 px 800, meta 13 px), raio 14, borda 2 px transparente; o ativo em `--jc-info-fundo` com borda `--jc-atual`. Alunos da turma com avatar de iniciais turquesa |
| **Modal** (`jc-modal`) | Véu `--jc-veu`, card 520 px, título 22 px 900, `destaque` opcional (faixa `--jc-chip` com o nome do que a ação afeta), corpo por projeção (`.jc-modal__calma` para o texto de apoio), botões à direita no slot `acoes` (secundário + principal/destrutivo). Fecha com Esc e clique no véu; o foco entra no modal ao abrir e volta ao botão que o abriu. **Variante `[especial]`** (JC0113, subida de nível): card de 560 px, raio 24, `--jc-especial-profundo` com borda 2 px `--jc-especial-borda` e `--jc-especial-brilho`, tudo centralizado, título 32 px em `--jc-texto-sobre-cor`, corpo em `--jc-especial-texto-suave`, botões no centro; o secundário lê `--jc-botao-sec-*` redefinidos para `--jc-especial-texto-suave`. Roxo nos dois temas (tokens fixos). Entra subindo em 0,5 s; com `prefers-reduced-motion`, sem animação. Slot `topo` para o que vem acima do título (a medalha do nível) |
| **Item de anexo** (`jc-item-anexo`) | Linha `--jc-chip`, raio 12, ícone de arquivo em quadrado azul de 36 px, nome 15 px 700, tamanho 13 px (`tamanhoLegivel`, vírgula decimal). Ações por projeção ("Baixar" é `jc-botao` secundário `[pequeno]`); barra de progresso e erro no slot `detalhe`; `[erro]` deixa a borda `--jc-erro` |
| **Área de upload** (`.jc-area-upload`) | Classe global em volta de um `<input type="file">` escondido (`.jc-oculto`): borda tracejada 2 px `--jc-atual`, fundo `--jc-info-fundo`, ícone de upload em círculo turquesa de 56 px, título 17 px 900, ajuda e um falso botão "Escolher arquivos" (o `<label>` é quem abre o seletor). Anel de foco na área inteira |
| **Sino** (`jc-sino`) | Botão redondo de 48 px com o fundo e a borda de `--jc-painel`. Dentro, o **sino com cara de disco voador** (JC0102, quadro C1 "O sino é a nave" da página *Sino* do canvas, tokens `--jc-disco-*`): puxador turquesa, corpo de cúpula com o alien dentro, borda que é o casco com três luzes e badalo amarelo embaixo. São **dois estados**, decididos só pelo número de não lidas: com **zero**, o sino flutua devagar; com **uma ou mais**, ele toca sem parar até a pessoa ler tudo (balança pendurado no puxador, o badalo bate, as luzes piscam, anéis de radar `--jc-disco-radar` saem do botão, brilho turquesa atrás e a pastilha dá um pulinho). Com `prefers-reduced-motion`, nada se move, os anéis não aparecem e o brilho fica parado. Não lidas numa pastilha `--jc-acao` (texto `--jc-acao-texto` 900, 22 px com aro de 2 px `--jc-borda-no`) saindo do canto de cima à direita; acima de 9, "9+", com o número exato no `aria-label`. O painel (360 px, raio 20, `--jc-painel` com desfoque) mostra as 10 mais recentes: cada aviso é um botão inteiro com título 14 px 800, texto 13 px e "há X" 12 px; o não lido tem fundo `--jc-info-fundo` e ponto laranja. "Marcar todas como lidas" em `--jc-link` e, no rodapé, "Ver todas" para `/{papel}/notificacoes` (a lista completa, em páginas de 20 com "Carregar mais", nas mesmas linhas do painel). Abrir não marca nada; o clique no aviso marca e navega. Esc e clique fora fecham, e o foco volta ao sino |
| **Conversa (histórico)** (`jc-conversa-etapa`) | Balões (raio `4px 18px 18px 18px`) com `jc-avatar` de 40 px (foto de perfil ou iniciais; o do aluno pelo `alunoId`, o do professor pelo `professorId` do parecer). Fala do aluno em painel com avatar turquesa, versão em `--jc-destaque`, "Vigente" e a produção em folha; fala do professor recuada 54 px, avatar roxo, caixa âmbar (revisão) ou verde (aprovado) com o selo. As iniciais vêm de `nomeAluno` / `nomeProfessor` (o rótulo pode ser "Você"); sem nome, do próprio rótulo |
| **Monitor da missão** (`jc-player-da-missao`, JC0132) | Canvas "Missão com vídeo", proposta A. O vídeo na largura toda, num painel `--jc-palco-fundo` (escuro nos dois temas) com borda 2 px `--jc-atual`, `--jc-palco-brilho` e raio 24. Em cima, faixa de 48 px: "Transmissão da nave · Capítulo N" em `--jc-palco-rotulo` 12 px 800 caixa alta, com uma luz que pulsa, e "0:35 · legenda no próprio vídeo" à direita. Tela 16:9 (raio 14) com o vídeo em `object-fit: contain`. **Capa:** botão redondo de 96 px `--jc-atual` com o triângulo e `--jc-atual-anel`, e a pílula "Assistir à missão · 0:35" em `--jc-palco-faixa`. **Fim:** véu `--jc-palco-veu`, "Fim do capítulo N", "Agora a missão é sua" (30 px 900) e **só** "Assistir de novo" (secundário com as variáveis `--jc-botao-sec-*` trocadas pelas do palco): o botão para a produção é o da barra de baixo, um principal por área. **Esperando dados:** anel girando e "Carregando o vídeo…" (RF17). Barra de controles: botão redondo de 44 px (reproduzir, pausar ou assistir de novo), tempo em algarismos de largura fixa, `<input type="range">` de 24 px com trilho de 6 px pintado até `--jc-progresso`, som e tela cheia (do monitor inteiro, com os controles). **Último trecho** (`final`, ADR-017): borda `--jc-especial-borda`, `--jc-especial-brilho`, botões em `--jc-especial` e rótulo "Transmissão final" em `--jc-especial-texto-suave`. Com `prefers-reduced-motion`, a luz e o anel param e o botão grande não cresce no hover. A tela da missão põe embaixo a barra com "O vídeo é opcional…" (RF19) e os botões |
| **Avatar** (`jc-avatar`) | Círculo com a **foto de perfil** (JC0064, ADR-013) ou, sem foto, as iniciais (primeira e última palavra). `[usuarioId]` busca a foto; `[nome]` dá as iniciais; `[cor]` `aluno` (`--jc-atual`, texto `--jc-texto-sobre-atual`) ou `professor` (`--jc-especial`, texto `--jc-texto-sobre-cor`); `[tamanho]` em px (48 no menu, 40 na conversa e em Turmas, 32 nos comentários, 96 em Configurações). Foto com `object-fit: cover`. Sempre `aria-hidden`: o nome está escrito ao lado. A foto vem como blob com o token (um `<img src>` não manda `Authorization`) e fica em cache por usuário, inclusive quem não tem foto |

### Gamificação

- **Mapa da trilha (dashboard, `jc-mapa-trilha`):** caminho sólido `--jc-trilha-feita`
  até a fase atual, tracejado depois. Geometria em `posicoes-do-mapa.ts` (função pura,
  testada com 3, 5 e 7 fases): medalhas a `158 + i × 868 ÷ (N − 1)` num `viewBox` de 1184,
  altura em onda (290, 240, 295, 250…; a última em 275), curvas com alças horizontais de
  41% do espaçamento. Tamanhos: atual 108, última 88, conquistada 80, bloqueada 72. Tudo
  em % de uma caixa com `aspect-ratio`, que encolhe até caber em 1280 px. O mapa é
  `aria-hidden`: a mesma informação está nos cards logo abaixo. Cada fase é a **medalha** dela (`frontend/public/medalha-faseN.svg`):
  colorida se conquistada ou atual, **em tons de cinza** se bloqueada, com selinho no
  canto de cima à direita (check verde, cadeado, cadeado roxo na Fase 5; embaixo ele
  cobriria a placa com o nome). A imagem é desenhada 35% maior que a caixa da medalha
  (`transform: scale(1.35)`): na arte B2 o disco ocupa ~60% do quadro, e assim ele volta
  ao tamanho da medalha antiga sem mexer na posição de rótulos e selos. A fase atual tem anel e brilho
  turquesa e o selo "Você está aqui". As posições saem da quantidade de fases vinda
  do banco (RNF14) — nunca fixas no código.
- **Imagens das medalhas (JC0135):** proposta B2 do canvas de medalhas, *Constelação em
  órbita, com nome*. SVG de 200 × 200, fundo transparente, 8–13 KB cada. O símbolo da
  fase desenhado por estrelas (pena, livro, compasso, gráfico, coroa sobre o artigo) num
  céu escuro, e o nome numa placa embaixo, em duas linhas. A importância sobe da Fase 1
  à 5: uma órbita com planeta por fase até a 3; aro fino na 1, duplo na 2, metálico da 3
  em diante; brilho na 4; a 5 em ouro, com raios e coroa. Cores turquesa, azul, laranja,
  verde e roxo com ouro. **O nome é fixo no arquivo**: renomear a medalha (RF90) muda o
  texto das telas, não a imagem. As letras são contorno da Nunito Black (OFL), e não
  `<text>`, porque o SVG aberto por `<img>` não lê a fonte que a página baixa. Os SVG têm
  as próprias cores, na mesma exceção das medalhas de nível. No login, as cinco aparecem como
  decoração, sem vir do banco. No cadastro, cada medalha acompanha uma fase da lista
  pública (`GET /api/fases/apresentacao`), pela ordem da fase.
- **Cards da trilha:** concluída (check verde + selo roxo "Emblema", se o emblema da fase
  foi obtido, + Revisitar), atual (destacado, selos das etapas com o estado de cada uma,
  "+XP", botão principal), bloqueada (tracejado, "Fase N · Bloqueada"), última fase (card
  roxo profundo com a coroa e "Liberada após a Fase N−1"). Um fio vertical liga os
  círculos. As etapas vêm do `FaseNaTrilhaDTO.etapas` (nome e estado), vazias em fase
  bloqueada.
- **Conquistas:** card de nível com o nome em 32 px, barra
  amarela de 12 px com brilho e a **escada** (um degrau por nível de `gam_nivel`, vindo em
  `ConquistasDTO.niveis`: passados em `--jc-sucesso-*`, o atual em `--jc-primaria`, os
  próximos em `--jc-chip`); grade de emblemas em ordem de fase, uma coluna por emblema
  (até 5 por linha), cada um com a medalha da fase em 110 px — conquistado com borda e
  brilho roxos e selo "Conquistado", bloqueado tracejado com a medalha em
  `grayscale(1)`. Emojis de `gam_emblema.icone` não aparecem na interface. O aviso de
  subida de nível não fica mais aqui: desde a JC0086 ele vai para o sino, como as outras
  notificações, e o banner roxo saiu (com o token `--jc-sobre-cor-translucido`, que só
  ele usava).
- **Fase concluída (resultado):** medalha grande com brilho amarelo, "Fase concluída!",
  emblema conquistado e fase liberada.
- **Frase da jornada (`jc-frase-da-jornada`, JC0129, RF89):** faixa entre o mapa e os
  cards do dashboard (canvas, página *Frase da jornada*, opção A). Card `--jc-painel`, raio
  20, padding `20px 24px`; rótulo "Frase da jornada" com o ícone `aspas` e o contador
  "N de M palavras" à direita. Um espaço por fase (caixa de 54 px, raio 14, trecho em
  `--jc-fonte-leitura` 22 px, legenda 12 px 800 embaixo): **conquistado** com borda 1,5 px
  `--jc-atual`, fundo `--jc-info-fundo` e `--jc-atual-brilho` (legenda `--jc-sucesso-texto`);
  **concluída sem palavra** em `--jc-chip` tracejado, com "sem palavra"; **atual** com
  "? ? ?" e borda 2 px tracejada `--jc-atual`; **bloqueado** com cadeado, `--jc-painel-fraco`
  e borda tracejada; a **última fase** bloqueada com o tracejado `--jc-especial`, como no
  mapa. Não é `aria-hidden`: cada espaço diz o estado por escrito. A tela de fase concluída
  **não** mostra a palavra (decisão de 10/11/2026).
- **Frase na conclusão da jornada:** só quando a última fase fecha (JC0127), um bloco
  `--jc-especial-profundo` com borda `--jc-especial-borda` e `--jc-especial-brilho`,
  rótulo "A mensagem do seu professor" (`--jc-especial-texto-suave`) e a frase inteira
  em `--jc-fonte-leitura` 34 px, `--jc-texto-sobre-cor`. Fase sem trecho é pulada.
- **Frase no cartão de Orientações (professor):** campo "Palavra da Fase N" (`jc-campo-linha`,
  até 40 caracteres) e a prévia das fases em caixas de 38 px: a fase aberta em turquesa
  ("editando"), a que não tem palavra em alerta (âmbar, tracejado), as outras em `--jc-chip`.
- **Nomes desta fase (professor, JC0130, RF90):** cartão acima da orientação na tela de
  Orientações (canvas, página *Nomes editáveis*, opção G). Campos `jc-campo-linha` de até
  150 caracteres: nome da fase, nome da medalha (com a medalha da fase em 56 px à
  esquerda) e, abaixo de uma linha `--jc-linha`, um campo por etapa ("Etapa N"). Rodapé
  com o aviso de que os avisos já enviados ficam com o nome antigo e "Salvar nomes",
  desabilitado enquanto nada mudou.
- **Medalhas de nível (JC0113):** uma por nível de `gam_nivel`, em
  `frontend/public/medalha-nivel{numero}.svg` (convenção pelo número, como as de fase
  pela ordem). Aro metálico com a cor subindo a cada nível (prata fosca, bronze,
  turquesa, ouro, roxo), céu espacial por dentro, uma estrela por nível, ícone central
  (broto, lápis, lupa, pena, átomo) e o nome em arco. **Arte provisória**, desenhada no
  canvas da gamificação; a definitiva substitui os arquivos sem mudar código. Os SVG
  têm as próprias cores, na mesma exceção à regra do hexadecimal do fundo espacial
  (seção 5): imagem não lê custom property.
- **Pop-up de subida de nível (`jc-celebracao-de-nivel`, JC0113):** `jc-modal
  [especial]` aberto pelo shell do aluno quando o contador do sino sobe e há aviso
  `NIVEL_ALCANCADO` não lido. No slot `topo`: rótulo "Novo nível" (13 px 800, caixa
  alta, `--jc-especial-texto-suave`) e a medalha do nível em 180 px sobre
  `--jc-recompensa-aura` (220 px), chegando com giro e escala em 0,9 s, e três estrelas
  piscando (`--jc-recompensa`, `--jc-xp-texto`, `--jc-especial-texto-suave`). Título
  neutro "Você chegou ao nível {nome}!", depois "Nível N alcançado com X XP." e o próximo
  nível ("Você chegou ao último nível da jornada." no último). Botões "Fechar"
  (secundário) e "Ver conquistas" (principal). Fechar por qualquer caminho marca o aviso
  como lido, e é isso que faz o pop-up aparecer uma única vez. Com
  `prefers-reduced-motion`, nada se mexe.

---

## 9. Ícones

- Traço, grade 24×24, `stroke-width: 2`, cantos arredondados (estilo Lucide),
  SVG inline com `currentColor`. Os desenhos são os do canvas.
- **Componente `jc-icone`** (`compartilhado/icone/`): `<jc-icone nome="cadeado" />`,
  com `tamanho` opcional (padrão 20). O `nome` tem um tipo fechado (`NomeIcone`), e um
  nome errado quebra o build. Ícone novo = um nome no tipo + um `@case` no template.
  O `play` (círculo com triângulo) marca a missão, que é um vídeo (ADR-017). Os controles
  do player da missão usam `reproduzir` (só o triângulo), `pausar`, `som`, `sem-som`,
  `tela-cheia` e `sair-tela-cheia` (JC0132).
  Não há biblioteca de ícones (decisão da JC0071).
- O ícone é sempre `aria-hidden`: quem dá nome é o texto ao lado ou o `aria-label`
  do botão. A estrela do XP é o único ícone preenchido.
- **Sem emoji na interface.** O `gam_emblema.icone` do banco não aparece na tela.
- Botão só com ícone tem `aria-label`.
- **Favicon** (`frontend/public/`): o livro da marca em turquesa (`turquesa-300`) sobre
  quadrado marinho (`marinho-900`, raio 7 em 32), com a estrela do XP (`amarelo-400`) no
  canto de cima à direita. O `favicon.svg` é a fonte; o `favicon.ico` (16, 32 e 48 px) é
  para navegador sem SVG e o `apple-touch-icon.png` (180 px, sem cantos arredondados,
  porque o iOS aplica a própria máscara) é para quem salva a página na tela do celular.
  Cores com hexadecimal no próprio SVG, como as medalhas: o arquivo é imagem, não lê token.

---

## 10. Acessibilidade

Contraste medido (WCAG 2.1; AA pede 4,5:1 para texto normal, 3:1 para texto grande
e ícones):

| Par | Escuro | Claro |
|---|---|---|
| Texto / painel | 16,9 | 18,0 |
| Texto secundário / painel | 11,3 | 10,4 |
| Texto suave / painel | 8,5 | 7,6 |
| Destaque / painel | 11,4 | 5,5 |
| Link / painel | 9,4 | 6,7 |
| Sucesso / fundo de sucesso | 9,2 | 8,3 |
| Alerta / fundo de alerta | 9,4 | 8,2 |
| Erro / fundo de erro | 8,0 | 6,8 |
| Info / fundo de info | 10,1 | 9,1 |
| Texto da folha / folha | 12,6 | 14,6 |
| Placeholder / campo | 5,7 | 4,8 (`#64748B`) |
| Bloqueio / fundo de bloqueio | 7,0 | 6,2 (`#475569`; era `#64748B`, 3,9) |

| Par fixo | Razão |
|---|---|
| Ação: `#0B1533` / `#FB923C` | 7,9 |
| Recompensa: `#422006` / `#FACC15` | 9,5 |
| Especial: branco / `#7C3AED` | 5,7 |
| Primária: branco / `#1D4ED8` | 6,7 |
| Atual forte: branco / `#0F766E` | 5,5 |
| Destrutivo: branco / `#DC2626` | 4,8 |
| Sucesso: branco / `#16A34A` | 3,3 — **só ícone** |

Painéis translúcidos foram medidos sobre `#050A1C`. Remedir se o fundo mudar.
Cálculo e método no ADR-008, seção 2.c.

- **Foco de teclado:** anel de 3 px em `--jc-destaque`, afastado 2 px (`outline-offset`).
  Nunca remover o `outline` sem substituto.
- Alvos clicáveis de pelo menos 40 px (os botões de ícone têm 40–48 px).
- Estados nunca só pela cor: todo selo tem texto, e revisão tem ícone e borda tracejada.

---

## 11. Divergências e pendências

| Item | Situação |
|---|---|
| Linha do stepper | O canvas usa uma cor própria para a linha dos passos; aqui ela usa os tokens do caminho do mapa (`--jc-trilha-*`), por ser o mesmo papel. Diferença pequena de tom, intencional |
| Armadilha de foco no modal | O foco entra e volta, mas o Tab ainda pode sair do modal para trás do véu. Pendente |
| "Arraste os PDFs para cá" | O canvas convida a arrastar arquivos; arrastar não está implementado nem pedido, então a área diz "Escolha" |
| Botão de remover arquivo | O canvas desenha 36 px; ficou 40 px pela regra de alvo da seção 10 |
| Pastilha do sino | O canvas marca a novidade com um ponto laranja; aqui o ponto virou uma pastilha com o número de não lidas, porque a JC0043 pede o contador |
| Voltar do histórico | O canvas volta para a fase; aqui volta para o resultado da etapa, como o botão de baixo, sem carregar a fase só para o rótulo |
| Medalhas bloqueadas no mapa | O canvas usa imagens em cinza separadas; aqui é a mesma imagem com `filter: grayscale(1)`, como pede a JC0071 (sem arquivo extra) |
| Posições do mapa | O canvas espaça 220, 220, 220, 210; aqui o espaçamento é uniforme para funcionar com qualquer quantidade de fases (diferença de até 9 unidades) |
| Rascunho automático no editor | Aparece no primeiro mockup, mas não é requisito — não implementar sem pedido |
| Protótipos do Figma | Não serão atualizados; divergência registrada no ADR-008, seção 4 |

---

## 12. Como mudar este documento

Mudanças pontuais são esperadas. O caminho:

1. **Mudar uma cor:** altere o valor em `_tokens.scss` **e** a linha correspondente da
   seção 3, no mesmo commit. Se for um par da seção 10, meça o contraste de novo.
2. **Mudar um componente:** altere o componente compartilhado em
   `frontend/src/app/compartilhado/` e a linha da seção 8. As telas herdam sozinhas.
3. **Criar um token ou componente novo:** só se houver dois usos concretos (CLAUDE.md,
   seção 11). Registre aqui.
4. **Mudar um princípio ou uma função de cor** (seções 1 e 4): é decisão de identidade —
   registrar também no ADR-008.

Commit: `docs(design): ...` para o documento; `style(frontend): ...` para a aplicação.
