# Relatório de Testes — Jornada Científica

**Data da execução:** 03/11/2026
**Commit medido:** backend em `da0c740` (depois das correções JC0125 e JC0126); frontend em `ed674e1` (depois da JC0127). O backend não mudou entre os dois commits.
**Ambiente:** Windows 11, Java 21.0.6, Spring Boot 3.5.16, Angular 20.3, Chrome Headless 156

---

## 1. Resumo

| Suíte | Testes | Passaram | Falharam | Ignorados | Tempo | Cobertura de linhas |
|---|---:|---:|---:|---:|---:|---:|
| Backend (JUnit 5) | 623 | 623 | 0 | 0 | 24,3 s | 74,0 % |
| Frontend (Jasmine + Karma) | 320 | 320 | 0 | 0 | 2,9 s | 67,6 % |
| **Total** | **943** | **943** | **0** | **0** | | |

Todos os testes automatizados passaram. A verificação manual de 27/10/2026 (seção 6)
encontrou dois defeitos de tela que os testes automatizados não pegaram: **JC0125 (#219)**
e **JC0126 (#220)**. Os dois foram corrigidos, com testes novos, e conferidos de novo no
sistema.

---

## 2. Estratégia

A estratégia segue o CLAUDE.md §6: **cada camada é testada do jeito mais barato que ainda
prova a regra**.

| Nível | O que testa | Ferramentas | Spring sobe? | Banco? |
|---|---|---|---|---|
| Unitário de domínio | Entidades, value objects e regras de negócio (`dominio/`) | JUnit 5 + AssertJ | Não | Não |
| Serviço | Casos de uso (`aplicacao/`), com repositórios e Facades de outros módulos simulados | JUnit 5 + Mockito | Não | Não |
| Controller | Rota, papel exigido, validação de entrada e formato da resposta (RFC 7807) | `@WebMvcTest` + MockMvc, serviço simulado | Só a camada web | Não |
| Arquitetura | Fronteira de módulo (quem pode importar quem) | Leitura dos imports no teste | Não | Não |
| Frontend | Componentes, páginas, serviços HTTP e guards | Jasmine + Karma, `HttpTestingController` | — | Não |
| Ponta a ponta | Fluxo completo contra o backend real | Roteiros Python por issue (não versionados) e conferência no navegador | Sim | Sim |

Nenhum teste automatizado depende de Postgres. Por isso a suíte roda em qualquer máquina
com Java e Node, sem Docker. O que só o banco garante (CHECKs, UNIQUEs e FKs dentro do
módulo) é conferido pelo Flyway com `ddl-auto: validate` ao subir a aplicação, e pelos
roteiros ponta a ponta.

---

## 3. Backend

### 3.1 Por tipo

| Tipo | Classes de teste | Testes |
|---|---:|---:|
| Unitário de domínio | 33 | 215 |
| Serviço (Mockito) | 36 | 287 |
| Controller (`@WebMvcTest`) | 16 | 121 |
| **Total** | **85** | **623** |

O teste de arquitetura (`TurmaSemDependenciasTest`) aparece na linha de domínio.

### 3.2 Por módulo

| Módulo | Classes | Testes | Linhas cobertas | Ramos cobertos |
|---|---:|---:|---:|---:|
| `comunidade` | 6 | 90 | 97,1 % | 89,1 % |
| `notificacao` | 8 | 35 | 97,3 % | 100 % |
| `biblioteca` | 3 | 30 | 87,3 % | 62,5 % |
| `arquivo` | 6 | 46 | 85,6 % | 91,4 % |
| `artigo` | 9 | 30 | 79,1 % | 66,5 % |
| `gamificacao` | 14 | 94 | 76,3 % | 72,3 % |
| `identidade` | 8 | 70 | 76,0 % | 77,8 % |
| `comum` | 1 | 8 | 74,0 % | 100 % |
| `submissao` | 9 | 90 | 72,9 % | 71,7 % |
| `turma` | 6 | 41 | 57,7 % | 47,1 % |
| `jornada` | 15 | 89 | 54,3 % | 53,2 % |
| **Total** | **85** | **623** | **74,0 %** (2.964 / 4.003) | **69,6 %** |

### 3.3 Por camada

| Camada | Linhas cobertas | Ramos cobertos |
|---|---:|---:|
| `dominio` | 89,4 % | 85,7 % |
| `aplicacao` | 72,0 % | 63,4 % |
| `api` | 70,3 % | 57,1 % |
| `infra` | 46,2 % | 25,0 % |

O domínio é a camada mais coberta, e é nela que moram as regras da seção 4. A `infra` tem
cobertura baixa porque reúne os repositórios Spring Data, que não têm código próprio, e os
seeds de demonstração.

### 3.4 Como a cobertura foi medida

O `pom.xml` não tem plugin de cobertura. A medição usou o JaCoCo 0.8.12 chamado só na
linha de comando, sem alterar o projeto:

```powershell
cd backend
.\mvnw.cmd org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report
# relatório em backend/target/site/jacoco/index.html
```

No frontend, a cobertura vem do `karma-coverage`, que já é dependência do projeto:

```powershell
cd frontend
npx ng test --watch=false --browsers=ChromeHeadless --code-coverage
# relatório em frontend/coverage/
```

---

## 4. Regras de domínio invioláveis e os testes que as provam

O CLAUDE.md §2 exige teste explícito para cada regra de domínio inviolável.

| Regra | Testes |
|---|---|
| **1. Submissão é imutável.** Nova tentativa é uma nova linha | `SubmissaoServiceTest.deveComecarComNumeroVersaoUmQuandoNaoHaSubmissaoAnterior`, `deveIncrementarNumeroVersaoAPartirDaUltimaSubmissao`, `reenvioDeArquivosDeveCriarNovaVersaoEAvisarAJornada`, `artigoFinalNaoMexeNasEtapasDeOrigem` |
| **2. Histórico é permanente** | `SubmissaoServiceTest.listarHistoricoDeveDelegarParaORepositoryOrdenadoPorVersaoDecrescente` |
| **3. Aprovação reversível; o XP fica** | `ProgressoEtapaTest.reenvioAposAprovadaDeveVoltarParaEmAnaliseSemAlterarXpJaConcedido`, `reaprovacaoNaoDeveContarComoPrimeiraAprovacaoDeNovo`; `ConcessaoDeXpServiceTest.naoDeveCreditarXpDeNovoAoReaprovarEtapaJaAprovada`, `deveManterOTotalDeXpAposUmaReaprovacao`, `reaprovacaoNaoPublicaEvento` |
| **4. Valor do momento** | `SubmissaoServiceTest.valorDoMomentoDeveSerAAprovadaMaisRecenteQuandoExisteAlguma`, `valorDoMomentoDeveCairParaAMaisRecenteEnviadaQuandoNenhumaFoiAprovada`, `valorDoMomentoDeveSerVazioQuandoNaoHaNenhumaSubmissao` |
| **5. Conteúdo das fases no banco** | `SeedCatalogoLocalTest`, `CatalogoDeFasesServiceTest` (as fases são lidas do banco; nenhuma etapa está escrita no código das telas) |
| **6. Todo endpoint verifica o papel** | 18 casos `isForbidden()` em 11 classes de controller e casos `isUnauthorized()` (sem token) em 13 classes de teste; `VerificacaoVinculoProfessorAlunoTest`, `AvaliacaoServiceTest.filaDePendentesSoTrazAlunosDasTurmasDoProfessor`, `detalheRecusaSubmissaoDeAlunoDeOutraTurma`; `SubmissaoServiceTest.deveRejeitarArquivoEnviadoPorOutroAluno`, `recusaCitacaoDeOutroAlunoAntesDeGravarVersao` |

O diagrama de estados (CLAUDE.md §10) está coberto por inteiro em `ProgressoEtapaTest`. São
11 testes, um por transição permitida e um por transição recusada.

**Limite conhecido:** as regras 1 e 2 são garantidas pela estrutura do código: `Submissao`
não tem setter e nenhuma rota apaga submissão ou feedback. Os testes provam o comportamento
esperado (cada envio gera uma versão nova). Nenhum teste tenta alterar uma linha antiga para
provar que isso falha.

---

## 5. Frontend

### 5.1 Por pasta

| Pasta | Arquivos `.spec.ts` | Testes |
|---|---:|---:|
| `paginas/` | 26 | 211 |
| `compartilhado/` (componentes reutilizáveis) | 17 | 64 |
| `nucleo/` (serviços HTTP, autenticação) | 9 | 32 |
| `layout/` | 2 | 12 |
| raiz (`app.spec.ts`) | 1 | 1 |
| **Total** | **55** | **320** |

### 5.2 Cobertura

| Métrica | Cobertura |
|---|---:|
| Instruções | 67,9 % (2.324 / 3.424) |
| Linhas | 67,6 % (2.180 / 3.223) |
| Funções | 61,3 % (543 / 886) |
| Ramos | 52,5 % (476 / 906) |

### 5.3 Arquivos sem spec

Destes, os que têm lógica e mereceriam teste:

- **Telas:** `login`, `mapa-trilha`, `historico-etapa`, `minha-turma`, `sem-turma`,
  `publicar-orientacao`, `foto-de-perfil`.
- **Autenticação:** `papel-guard.ts` e `token-interceptor.ts`.
- **Serviços HTTP:** `jornada`, `submissao`, `avaliacao`, `turma`, `orientacao`, `arquivo`,
  `beneficio`, `figura`, `gamificacao`, `whatsapp`, `fase-apresentacao`.

Os serviços HTTP sem spec são exercitados indiretamente pelos specs das telas, que
simulam as respostas com `HttpTestingController`.

---

## 6. Verificação manual e ponta a ponta

Além da suíte automatizada, cada issue entregue foi conferida de ponta a ponta contra o
backend real, com roteiros Python que fazem as chamadas HTTP como aluno e como professor.
As telas foram conferidas no navegador com o roteiro da conferência visual. Esses roteiros
ficaram fora do repositório e não entram nos números acima.

Em 27/10/2026, ao capturar as 24 telas do manual do usuário, o fluxo completo foi
percorrido com a aluna de demonstração Marina Souza: as 5 fases, com aprovação da
professora em cada etapa, até a edição final. Esse passeio encontrou dois defeitos:

| Issue | Defeito | Por que os testes não pegaram | Correção |
|---|---|---|---|
| **JC0125 (#219)** | O contador do `jc-editor-rico` fica em 0 quando o texto vem carregado. Na edição final, isso trava o botão **Enviar artigo final** até o aluno digitar algo em cada seção. | `editor-rico.spec` testa citações e a barra de formatação, mas não o contador. As telas que usam o editor também não verificam o contador com texto carregado. | PR #222. O ngx-quill põe o texto inicial com origem `'silent'`, que não dispara `text-change`; o editor agora conta também ao ser criado. Testes novos em `editor-rico.spec` e `edicao-final.spec`. |
| **JC0126 (#220)** | A exportação LaTeX (`GET /api/artigo/exportacao`) existe e tem teste no backend, mas nenhuma tela a chama. | O backend está testado (`ArtigoControllerTest`, `ExportacaoArtigoServiceTest`). Falta um teste que liga requisito → tela. | PR #223. Botão **Exportar para o Overleaf (.zip)** no preview da Fase 5. Testes novos em `artigo-service.spec` e `preview-artigo.spec`. |

Em 03/11/2026, as telas `06-escrita`, `10-edicao-final` e `11-preview-do-artigo` do manual
foram capturadas de novo: o contador mostra o tamanho do texto carregado em todas as
seções, e o botão de exportar baixa o `.zip`. O RF86 voltou para ✅ em `requisitos.md`.

A conferência do `.zip` mostrou um ponto que não é defeito de tela: o `artigo.tex` usa a
classe `article` comum e o pacote não traz o estilo da SBC, ao contrário do que propunha o
ADR-001. Em 03/11/2026 ficou decidido manter o LaTeX comum (ADR-001, seção 11).

---

## 7. Requisitos não funcionais medidos

Os requisitos de tela e de tempo não cabem em teste unitário: dependem do navegador, da
rede e do backend de verdade. Eles foram medidos com roteiros que dirigem o Chrome
headless pelo protocolo de depuração (Chrome DevTools Protocol), sem dependência nova no
projeto. Como os roteiros da seção 6, eles ficaram fora do repositório. Os roteiros só
navegam e abrem modais, sem gravar nada no banco.

### 7.1 Telas a partir de 1280 px (RNF12, JC0046)

Medido em 14 e 15/11/2026 (PR #237). Foram 74 telas de aluno e professor em 1280×720,
1366×768, 1440×900 e 1920×1080, nos temas escuro e claro, e quatro modais abertos. Em cada
tela o roteiro mede se a página rola na horizontal e se algum elemento passa da borda, e
tira um print.

| Rodada | Medições | Rolagem horizontal | Elemento fora da borda |
|---|---:|---:|---:|
| 74 telas, tema escuro | 296 | 0 | 0 |
| Modais e aba "Já avaliadas" | 20 | 0 | 0 |
| Tudo acima no tema claro | 316 | 0 | 0 |

A rodada achou dois defeitos, corrigidos no mesmo PR:

| Defeito | Causa | Correção |
|---|---|---|
| Botões espremidos em duas linhas nos rodapés com texto ao lado ("Salvar nomes", "Cadastrar benefício", ações da introdução da fase) | Num contêiner flex, o navegador encolhe primeiro o item que pode quebrar linha | `white-space: nowrap` no `jc-botao`; rodapé da introdução da fase com `flex-wrap` e coluna principal com `min-width: 0` |
| Rolagem horizontal da página inteira na aba "Já avaliadas" da fila de avaliação | O rótulo `.jc-oculto` da coluna de ações (`position: absolute`) escapava do `overflow-x` do wrapper; e a tabela pedia 1093 px numa área de 862 | Wrapper com `position: relative`; células mais estreitas, data e hora em duas linhas |

Ficaram sem medição, por falta de dados no banco local: o detalhe de uma postagem da
comunidade, o modal de excluir material da biblioteca e a celebração de nível.

### 7.2 Tempo das transições (RNF05, JC0047)

**Ambiente de referência.** Notebook com AMD Ryzen 5 5500U e 18 GB de RAM, Windows 11. O
backend roda local (Java 21.0.6, Spring Boot 3.5.16, perfis `local,demo`) e o banco é o
PostgreSQL 16.15 no Docker. O frontend é o **build de produção** (`ng build`), servido com
gzip e cache de arquivos com hash, como o manual de implantação (seção 7.2) manda fazer com o
Nginx. O `ng serve` não serve de referência: ele é o modo de desenvolvimento, sem
otimização, e daria números piores que os reais. O navegador é o Chrome 157 headless, numa
janela de 1440×900.

**Duas condições de rede:**
- **local:** sem limite, o navegador na mesma máquina do servidor;
- **limitada:** 10 Mbps de download, 5 Mbps de upload e 40 ms de latência, emulados pelo
  próprio Chrome. É a referência mais próxima de um aluno em casa ou na rede do campus.

**Como cada transição é medida.** O relógio começa no clique (no login) ou na troca de rota
dentro da SPA, como um `routerLink`. Ele para quando a tela assenta: nenhuma requisição
aberta e nenhuma mudança no DOM por 600 ms. O tempo registrado vai até a última mudança no
DOM ou a última resposta de rede, o que vier depois, e não inclui os 600 ms de espera. Ele
se divide em:
- **API:** do início até a última resposta da API;
- **render:** do fim da API até a última mudança no DOM;
- **1ª reação:** quanto tempo a tela leva para mudar alguma coisa depois do clique. É o
  "estado de carregamento imediato" que a issue pede quando o tempo passa do limite.

Foram 10 amostras por fluxo em cada condição (5 nas cargas completas), com o backend já
aquecido. A **primeira carga** limpa o cache do navegador antes de cada amostra, então
baixa o HTML, o JavaScript, o CSS e as imagens do zero.

| Fluxo | Chamadas à API | Local p50 / p90 / máx (ms) | API / render, local (ms) | Rede limitada p50 / p90 / máx (ms) | Estáticos baixados, limitada (KB) | 1ª reação, pior (ms) |
|---|---:|---|---|---|---:|---:|
| Primeira carga (sem cache): /login | 0 | 99 / 128 / 128 | 0 / 104 | 1027 / 1046 / 1046 | 902 | 78 |
| Primeira carga (sem cache): /aluno/dashboard | 7 | 187 / 322 / 322 | 174 / 57 | 1077 / 1105 / 1105 | 940 | 78 |
| Recarga (com cache): /aluno/dashboard | 7 | 201 / 226 / 226 | 189 / 15 | 314 / 329 / 329 | 2 | 81 |
| Login → dashboard (aluno) | 8 | 228 / 578 / 676 | 327 / 9 | 251 / 286 / 357 | 0 | 12 |
| Dashboard → fase | 3 | 61 / 68 / 88 | 57 / 6 | 80 / 82 / 83 | 0 | 12 |
| Fase → tarefa (envio de arquivos) | 3 | 70 / 88 / 97 | 68 / 5 | 80 / 80 / 81 | 0 | 14 |
| Fase → tarefa (escrita, editor Quill) | 5 | 60 / 77 / 250 | 47 / 36 | 97 / 103 / 271 | 2 | 7 |
| Tarefa → resultado | 6 | 79 / 85 / 92 | 67 / 15 | 92 / 108 / 346 | 0 | 10 |
| Resultado → histórico | 2 | 40 / 67 / 185 | 47 / 11 | 87 / 97 / 98 | 0 | 8 |
| Dashboard → conquistas | 2 | 33 / 40 / 44 | 33 / 2 | 79 / 80 / 81 | 0 | 7 |
| Fase 5 → edição final (artigo completo) | 5 | 128 / 148 / 168 | 79 / 55 | 159 / 166 / 195 | 0 | 10 |
| Dashboard → preview do artigo | 2 | 49 / 58 / 67 | 42 / 10 | 86 / 99 / 101 | 0 | 7 |
| Edição final → histórico | 2 | 45 / 48 / 49 | 29 / 16 | 105 / 108 / 110 | 0 | 8 |
| Login → fila de avaliação (professor) | 5 | 150 / 171 / 174 | 150 / 6 | 187 / 200 / 201 | 0 | 5 |
| Fila → avaliação | 3 | 43 / 62 / 68 | 34 / 14 | 89 / 96 / 153 | 0 | 7 |
| Fila → orientações | 4 | 56 / 67 / 73 | 56 / 4 | 73 / 95 / 146 | 0 | 9 |
| Fila → turmas | 8 | 42 / 55 / 66 | 45 / 2 | 139 / 155 / 217 | 0 | 8 |

**Backend frio.** Com o backend recém-reiniciado (JVM e pool de conexões frios), uma amostra
de cada fluxo deu no máximo 536 ms, na primeira carga do dashboard. A primeira chamada de
todas depois do start (o login de preparação do roteiro) ficou fora da medição.

**Resultado.** Todas as transições ficaram abaixo de 2 s nas duas condições. O pior caso é
a primeira carga sem cache em rede limitada, com cerca de 1,1 s. Quase tudo é o download
dos estáticos (900 KB, dos quais 250 KB de JavaScript e CSS compactados e o resto nas
imagens das medalhas). Dentro do app, depois da primeira carga, nenhuma transição passou
de 350 ms. A tela reage ao clique em até 15 ms; nas cargas completas, a primeira mudança
aparece em até 81 ms. Nenhuma correção de desempenho foi necessária.

**Observações registradas, sem correção:**

| Observação | Causa | Correção possível |
|---|---|---|
| Na entrada no app (login ou recarga do dashboard), `GET /api/jornada` e `GET /api/gamificacao/conquistas` saem duas vezes cada | O shell busca a trilha e as conquistas se ainda não estão em memória, e o dashboard força uma busca nova das duas (`dashboard.ts`, `ngOnInit`) para mostrar o progresso atualizado. Na primeira abertura as duas coisas coincidem | O dashboard só forçar a busca quando a trilha em memória já existia. Não foi feito: as chamadas saem em paralelo, o pior caso (676 ms) fica 3 vezes abaixo do limite e a mudança mexeria na regra de cache do shell |
| A tela de Conquistas baixa cerca de 540 KB de imagens na primeira visita | As cinco medalhas são PNG de cerca de 110 KB cada | Converter para WebP. Fica para quando o servidor de implantação estiver definido, com a medição repetida na rede de lá |

### 7.3 Navegadores (RNF11, JC0045)

Rodada de 16/11/2026, no mesmo ambiente da seção 7.2 (build de produção, Windows 11,
janela de 1440×900). O mesmo roteiro, escrito com Playwright, rodou em cada navegador:

| Navegador | Versão | Motor | Como rodou |
|---|---|---|---|
| Google Chrome | 157.0.8103.78 | Blink | o instalado na máquina |
| Microsoft Edge | 157.0.4341.60 | Blink | o instalado na máquina |
| Mozilla Firefox | 159.0 | Gecko | build do Playwright |
| Safari (motor) | WebKit 27.2 | WebKit | build do Playwright para Windows |

O Safari só existe no macOS. O que rodou foi o **WebKit**, o motor do Safari, numa build
para Windows. Ele cobre o motor de layout, o JavaScript e as APIs do navegador, mas não o
Safari em si. Ver a pendência no fim desta seção.

| Fluxo | O que o roteiro faz e confere | Chrome | Edge | Firefox | WebKit |
|---|---|:-:|:-:|:-:|:-:|
| Cadastro | Abre `/cadastro` e preenche os quatro campos (não envia) | ✅ | ✅ | ✅ | ✅ |
| Login e dashboard | Entra como aluno pelo formulário; o dashboard abre com o mapa da trilha | ✅ | ✅ | ✅ | ✅ |
| Navegação | Percorre os seis itens do menu lateral e confere a rota de cada um | ✅ | ✅ | ✅ | ✅ |
| Tema | Troca para o modo claro e volta ao escuro | ✅ | ✅ | ✅ | ✅ |
| Editor Quill | Digita no editor do título, aplica negrito pela barra e confere o contador de caracteres (não envia) | ✅ | ✅ | ✅ | ✅ |
| Download de anexo | Baixa o anexo da orientação da Fase 1; o arquivo chega inteiro | ✅ | ✅ | ✅ | ✅ |
| Upload de PDF | Escolhe um PDF na tarefa "Artigos de Referência"; o navegador manda `multipart/form-data` com o arquivo inteiro e a tela mostra "Enviado" | ✅ | ✅ | ✅ | ✅ |
| Exportar `.zip` | Como a aluna que concluiu a jornada, abre o preview e exporta o artigo; o arquivo é um `.zip` válido | ✅ | ✅ | ✅ | ✅ |
| Avaliação do professor | Entra como professor, troca de aba na fila, abre uma produção e escreve o parecer; o botão Aprovar fica habilitado (não envia) | ✅ | ✅ | ✅ | ✅ |

**Nada foi gravado no banco.** O upload é interceptado no navegador: o roteiro confere o
que o navegador mandou e responde no lugar do servidor. No WebKit, a interceptação do
Playwright não mostra o conteúdo de arquivos dentro do `multipart`. Por isso o roteiro
manda o mesmo arquivo por `XMLHttpRequest` (o mecanismo que o `HttpClient` do Angular
usa) a um servidor de eco local, que confere se o PDF chegou inteiro. Nos quatro
navegadores chegou.

**Os prints das telas** (dashboard, editor, upload, preview e avaliação) saem iguais nos
quatro navegadores: mesmo layout, mesmas fontes, mesmos ícones.

**Análise do código.** O frontend não usa API de navegador nem CSS sem suporte nas versões
correntes dos quatro. Os recursos mais novos são `accent-color`, `aspect-ratio` e
`backdrop-filter`; o build acrescenta o prefixo `-webkit-backdrop-filter` para Safari mais
antigo. O build segue a lista de navegadores padrão do Angular 20 (as duas últimas versões
de Chrome, Edge, Firefox e Safari).

**Mensagens no console, nenhuma de defeito:**

| Mensagem | Navegadores | Por que não é defeito |
|---|---|---|
| `404` ao carregar recurso | Chrome, Edge, WebKit (o Firefox não registra) | É a foto de perfil de quem não tem foto: a rota responde 404 de propósito e a tela mostra as iniciais (`foto-de-perfil-service.ts`) |
| `/api/notificacoes/nao-lidas due to access control checks` | WebKit | Requisição cancelada no meio, porque a página trocou (logout ou navegação completa). O WebKit registra esse cancelamento como falha de CORS. O erro é tratado em `notificacao-service.ts` e, fora desse instante, o contador do sino carrega normalmente no WebKit |

**Hipótese descartada.** A função `dispararDownload` revoga a URL do Blob logo depois do
clique, e isso costuma cancelar downloads em alguns navegadores. Firefox e WebKit
baixaram o anexo e o `.zip` normalmente, então não houve mudança.

**Pendência conhecida:** a rodada não passou pelo Safari de verdade, porque não há Mac
disponível. Antes da entrega, vale abrir o sistema num Mac e repetir à mão o login, o
editor, um upload e o download do `.zip` (roteiro de ponta a ponta, item p13).

---

## 8. Lacunas e próximos passos

1. **Controllers sem `@WebMvcTest`:** `SubmissaoController` (envio e histórico do aluno)
   e `ProfessorOrientacaoController`. O serviço por trás de cada um está testado, mas a
   rota, o papel exigido e a validação de entrada não estão.
2. **Serviços sem teste:** `TrilhaService` (mapa da trilha), `ConquistasService`,
   `OrientacaoService` e `HistoricoSubmissaoService`, todos com 0 % de linhas cobertas.
   `TurmaService` está com 15 %. São os pontos que mais derrubam a cobertura de `jornada`
   e `turma`.
3. **Guard e interceptor de autenticação** no frontend não têm spec.
4. **Testes de integração com Postgres** (Testcontainers) cobririam CHECKs e UNIQUEs que hoje
   só o Flyway e os roteiros manuais exercitam. Isso exigiria uma dependência nova e não foi
   feito.

---

## 9. Como reproduzir

```powershell
# Backend: 623 testes
cd backend
.\mvnw.cmd test

# Frontend: 320 testes
cd frontend
npx ng test --watch=false --browsers=ChromeHeadless
```

O resultado de cada classe do backend fica em `backend/target/surefire-reports/`.
