# Requisitos — Jornada Científica

Este arquivo é citado no `CLAUDE.md` e nos ADRs, mas nunca existiu no repositório. Os
códigos RF viviam apenas no Javadoc dos controllers e em alguns comentários de
serviço, migration e componente Angular.

**O que este documento é:** um levantamento do que o código sustenta hoje, a partir da
varredura do Javadoc e do código de produção em `backend/` e `frontend/`.

**O que este documento NÃO é:** a especificação original. Os textos da Parte 1 descrevem
o comportamento *implementado* sob cada código RF; não são a redação oficial do
requisito, que continua fora do repositório. Nenhum requisito foi inventado aqui: tudo
que aparece nas Partes 1 a 3 tem código correspondente. A Parte 4 é a exceção: são
requisitos pedidos nas reuniões de orientação e ainda não implementados.

- **Referência:** commit `8691622`
- **Data do levantamento:** 10/09/2026
- **Companheiro:** [estado-da-implementacao.md](estado-da-implementacao.md)

---

## Parte 1 — Requisitos implementados

Ordenado por código RF. A coluna **Rota** traz o endpoint do controller; quando o
código RF aparece só no frontend, a coluna traz a rota de tela do Angular.

### 1.1 Requisitos citados no Javadoc dos controllers

| RF | O que faz | Módulo | Rota |
|---|---|---|---|
| RF06 | Devolve o XP total do aluno e o nível atual, com a barra de progresso para o próximo nível | `gamificacao` | `GET /api/gamificacao/conquistas` |
| RF07 | Devolve os emblemas do aluno, separando os conquistados dos ainda bloqueados | `gamificacao` | `GET /api/gamificacao/conquistas` |
| RF09 | Devolve a trilha do aluno: as cinco fases com estado e progresso | `jornada` | `GET /api/jornada` |
| RF10 | Orientação do professor na fase — publicar/revisar o texto, anexar arquivos, excluir anexo, listar as fases com a orientação já publicada, e baixar o anexo | `jornada`, `arquivo` | `GET /api/jornada/fases/{faseId}`<br>`GET /api/professor/fases`<br>`PUT /api/professor/fases/{faseId}/orientacao`<br>`POST /api/professor/fases/{faseId}/orientacao/anexos`<br>`DELETE /api/professor/fases/{faseId}/orientacao/anexos/{arquivoId}`<br>`GET /api/arquivos/{arquivoId}` |
| RF12 | Desbloqueio sequencial das fases: a Fase 1 nasce aberta e cada fase seguinte abre quando todas as etapas obrigatórias da anterior já tiverem sido aprovadas. A trilha diz quais estão liberadas, e o detalhe de fase bloqueada é recusado com 409 (`codigo: FASE_BLOQUEADA`), assim como o envio de produção nela | `jornada` | `GET /api/jornada`<br>`GET /api/jornada/fases/{faseId}`<br>`POST /api/jornada/etapas/{etapaId}/submissoes` |
| RF13 | Detalhe da fase para o aluno: orientação do professor com anexos, etapas, estado de cada etapa e progresso — e a contraparte do professor, que publica esse conteúdo | `jornada`, `arquivo` | mesmas rotas de RF10 |
| RF20 | Envio de arquivos (PDFs de artigos de referência) pelo aluno — de 3 a 5, configurados na etapa (JC0079): um arquivo por requisição, e depois a submissão que os agrupa; numa nova versão, a lista parte dos PDFs da última entrega; inclui o download desses arquivos | `submissao`, `arquivo` | `POST /api/jornada/etapas/{etapaId}/arquivos`<br>`POST /api/jornada/etapas/{etapaId}/submissoes/arquivos`<br>`GET /api/arquivos/{arquivoId}` |
| RF24 | Submete a produção escrita ou os arquivos do aluno para avaliação do professor, sempre criando uma nova versão | `submissao` | `POST /api/jornada/etapas/{etapaId}/submissoes`<br>`POST /api/jornada/etapas/{etapaId}/submissoes/arquivos` |
| RF25 | Organiza a fase em sub-etapas sequenciais quando ela exige várias produções: o detalhe da fase diz qual etapa está liberada e qual é a atual, e o envio numa etapa ainda bloqueada é recusado com 409 (`codigo: ETAPA_BLOQUEADA`) | `jornada` | `GET /api/jornada/fases/{faseId}`<br>`POST /api/jornada/etapas/{etapaId}/submissoes` |
| RF26 | Fila de avaliação do professor: submissões aguardando parecer, as que esperam há mais tempo primeiro, com nome do aluno e tempo de espera — e a lista dos pareceres que ele já registrou | `submissao` | `GET /api/avaliacao/pendentes`<br>`GET /api/avaliacao/avaliadas` |
| RF27 | Abre uma submissão específica com todo o histórico do aluno naquela etapa, para o professor avaliar a evolução, e registra o parecer | `submissao` | `GET /api/avaliacao/submissoes/{submissaoId}`<br>`POST /api/avaliacao/submissoes/{submissaoId}/feedback` |
| RF28 | O parecer aprova ou pede revisão e move o estado da etapa de acordo | `submissao` | `POST /api/avaliacao/submissoes/{submissaoId}/feedback` |
| RF35 | Emblemas: catálogo e concessão, apresentados na tela de conquistas | `gamificacao` | `GET /api/gamificacao/conquistas` |
| RF36 | Aviso de subida de nível. Desde a JC0086, no sino: a `gamificacao` publica `SubidaDeNivelEvent` e o `notificacao` grava o aviso `NIVEL_ALCANCADO` | `gamificacao` → `notificacao` | rotas da central (RF79) |
| RF48 | Tela de Configurações da conta, para aluno e professor: nome, e-mail, foto, senha; curso (aluno) e WhatsApp (professor) | `identidade` | `/aluno/configuracoes`, `/professor/configuracoes` |
| RF57 | O usuário troca o próprio nome completo, e o menu mostra o nome novo sem novo login. **Sem instituição** (decisão de 24/10/2026): só alunos da UFPR usam a plataforma, e a afiliação do artigo é fixa, "Universidade Federal do Paraná" | `identidade` | `PUT /api/usuarios/eu/nome` |
| RF60 | E-mail institucional só leitura: aparece em Configurações, não tem rota de troca, e um e-mail mandado no corpo de `PUT /eu/nome` é ignorado | `identidade` | `PUT /api/usuarios/eu/nome` |
| RF86 | Edição final do artigo: o rascunho traz as oito seções (Título, Introdução, Fundamentação, Metodologia, Resultados, Resumo, Conclusão, Palavras-chave), cada uma com o texto da última versão enviada do artigo final ou, na primeira vez, o valor do momento da etapa de origem, e o valor atual da origem para reimportar. O envio passa pela submissão comum, no formato `ARTIGO_FINAL`, com o limite de tamanho da etapa de origem em cada seção; as etapas de origem não mudam. O preview e a exportação da Fase 5 leem o artigo final quando ele existe (ADR-014) | `artigo`, `submissao` | `GET /api/artigo/edicao-final`<br>`POST /api/jornada/etapas/{etapaId}/submissoes` |

### 1.2 Requisitos citados fora do Javadoc de controller

Estes códigos RF existem no código, mas em serviço, entidade, migration ou componente
Angular — não em controller. Estão aqui para o levantamento não perdê-los.

| RF | O que faz | Onde está citado | Rota / tela |
|---|---|---|---|
| RF05 | Identificação do usuário e progresso (XP, nível) sempre visíveis na moldura de toda tela autenticada | `frontend` — `layout/shell/shell.ts` | toda rota sob `/aluno` e `/professor` |
| RF08 | Tabela de níveis: cinco níveis configuráveis em banco, do Iniciante ao Cientista | `gamificacao` — `dominio/Nivel.java`, `ConquistasService`, migration `V11` | `GET /api/gamificacao/conquistas` |
| RF14 | Concede XP quando uma submissão é aprovada | `gamificacao` — `ConcessaoDeXpService`, `OuvinteDeSubmissaoAprovada` | reação a `SubmissaoAprovadaEvent` (sem rota) |
| RF15 | Missão interativa da fase como passo do percurso (introdução → missão → escrita) | `frontend` — `paginas/aluno/missao/missao.ts`, `fase-introducao.ts` | `/aluno/fases/:faseId/missao` |
| RF21 | Campo de produção com contador de caracteres e limites vindos da configuração da etapa em banco, nunca fixados na tela — inclui o editor de texto formatado (Quill/Delta) | `frontend` — `editor-rico.ts`, `campo-texto.ts`; `submissao` — `NovaSubmissaoRequest`; `SeedCatalogoLocal` | `/aluno/fases/:faseId/etapas/:etapaId/escrita` |
| RF22 | Seção expansível de dicas contextuais durante a tarefa de escrita, com o texto vindo da etapa em banco | `frontend` — `tarefa-escrita.ts` / `.html`; `jornada` — `SeedCatalogoLocal` | `/aluno/fases/:faseId/etapas/:etapaId/escrita` |
| RF23 | Retorno ao conteúdo introdutório da fase antes de submeter a tarefa | `frontend` — `tarefa-escrita.ts` (`voltarParaOrientacao`) | `/aluno/fases/:faseId/etapas/:etapaId/escrita` |
| RF30 | Apresenta ao aluno o feedback de uma submissão aprovada | `frontend` — `resultado-etapa.ts` / `.html` | `/aluno/fases/:faseId/etapas/:etapaId/resultado` |
| RF31 | Apresenta ao aluno o pedido de revisão do professor | `frontend` — `resultado-etapa.ts` / `.html` | `/aluno/fases/:faseId/etapas/:etapaId/resultado` |
| RF32 | Permite ao aluno reenviar a produção depois de um pedido de revisão | `frontend` — `resultado-etapa.ts` / `.html` | `/aluno/fases/:faseId/etapas/:etapaId/resultado` |
| RF33 | Concede XP quando uma fase é concluída | `gamificacao` — `ConcessaoDeXpService`, `OuvinteDeFaseConcluida` | reação a `FaseConcluidaEvent` (sem rota) |
| RF34 | Concede o emblema da fase quando todas as etapas obrigatórias dela são aprovadas | `gamificacao` — `ConcessaoDeEmblemaService`, `Emblema`; `jornada` — `Etapa`; migration `V12` | reação a `FaseConcluidaEvent` (sem rota) |

### 1.3 Códigos RF que o código não usa

O `CLAUDE.md` menciona a faixa **RF01–RF65**. Fora os listados acima, nenhum outro
código aparece no repositório. Dois casos merecem registro:

- **RF25** — resolvido em JC0075: o requisito original é a progressão sequencial entre as
  produções de uma fase, e agora está anotado no Javadoc de
  `JornadaController.obterDetalheDaFase` (ver a tabela 1.1). O que `CLAUDE.md` (seção 6) e
  `docs/estado-da-implementacao.md` atribuíam a RF25 — o endpoint de histórico — continua
  sendo outro requisito: ver RF69 na Parte 2.
- **RF20** — a linha da tabela 1.1 continua descrevendo o envio de PDFs, mas esse **não**
  é o RF20 da especificação original, que é a tarefa prática de escrita com enunciado
  contextualizado (hoje em `tarefa-escrita.ts`). JC0073 corrigiu a numeração do fluxo de
  escrita (RF20–RF23); a citação de RF20 em `tarefa-arquivos.ts` e em
  `SeedCatalogoLocal.criarEtapaArtigosDeReferenciaSeNaoExistir` ficou pendente, porque o
  envio de arquivos como produção do aluno não tem RF próprio na v1.1 e escolher um
  número é decisão de requisito, não de código.
- **RNF04, RNF06, RNF14** — requisitos *não funcionais*, citados no `CLAUDE.md`, nos
  ADRs e no código (`tarefa-arquivos.ts`, `ArquivoController`). Fora do escopo desta
  tabela, que é só de RF.

---

## Parte 2 — Capacidades implementadas sem RF documentado

Tudo abaixo tem código de produção funcionando e **nenhum código RF atribuído no
Javadoc**. A numeração começa em RF66 apenas para dar um identificador à conversa.

> ⚠️ Todos os itens desta parte estão marcados **PROPOSTO — confirmar com a
> orientadora**. Podem já estar cobertos por um RF da especificação original que não
> chegou ao código, podem virar RF novo, ou podem ser RNF.

### RF66 — Cadastro público de aluno
**PROPOSTO — confirmar com a orientadora**

O aluno cria a própria conta sem intervenção do professor, e já recebe o JWT para seguir
direto para a jornada. Endpoint público.

- Módulo: `identidade` · Rota: `POST /api/auth/cadastro` · Tela: `/cadastro`
- A tela apresenta as fases antes de a pessoa ter conta: módulo `jornada`, rota pública
  `GET /api/fases/apresentacao` (ordem, nome da fase e nomes das etapas, vindos do banco
  pela RNF14). Só o `GET` é liberado sem token.
- O Javadoc diz literalmente *"Sem codigo de RF: docs/requisitos.md ainda nao existe
  neste repositorio."*

### RF67 — Autenticação por e-mail institucional e senha, com papéis
**PROPOSTO — confirmar com a orientadora**

Login de aluno ou professor devolvendo um JWT; o papel no token define o que cada um
enxerga (`hasRole('ALUNO')` / `hasRole('PROFESSOR')` em todo endpoint, guard por papel
na rota-mãe do Angular).

- Módulo: `identidade` · Rota: `POST /api/auth/login` · Tela: `/login`
- Mesmo Javadoc explicitamente sem RF.
- **Possível RNF:** a regra 6 da seção 2 do `CLAUDE.md` trata disso como restrição
  transversal, o que costuma virar RNF e não RF.

### RF68 — Consulta dos dados do usuário autenticado
**PROPOSTO — confirmar com a orientadora**

Devolve nome e papel de quem está logado. É o que alimenta a identificação no menu
lateral.

- Módulo: `identidade` · Rota: `GET /api/usuarios/eu`
- **Pode já estar coberto por RF05** ("identificação do usuário sempre visível"), que o
  `shell.ts` cita. Se estiver, basta anotar RF05 no Javadoc e apagar este item.

### RF69 — Histórico versionado das submissões da etapa, com o valor do momento
**PROPOSTO — confirmar com a orientadora**

Lista todas as versões que o aluno enviou numa etapa, da mais recente para a mais
antiga, com o feedback de cada uma, e marca qual delas é o **valor do momento** (regra 4
do `CLAUDE.md`: a mais recente aprovada; se nenhuma foi aprovada, a mais recente
enviada). O cálculo mora em um único método de domínio, `SubmissaoService.valorDoMomento`.

- Módulo: `submissao` · Rota: `GET /api/jornada/etapas/{etapaId}/submissoes`
- Telas: `/aluno/fases/:faseId/etapas/:etapaId/historico` e o componente de conversa
  embutido na tela de escrita
- **Confirma a suspeita.** O `docs/estado-da-implementacao.md` atribui RF25 a este
  endpoint, e o `CLAUDE.md` cita RF25 ao lado de RF24 no exemplo de Javadoc — mas o
  Javadoc real do método não tem código nenhum. Se RF25 for mesmo este requisito, o
  caminho é anotar RF25 no controller em vez de criar RF69.

### RF70 — Reabertura de etapa já aprovada, exigindo nova aprovação
**PROPOSTO — confirmar com a orientadora**

Item aprovado continua editável: ao submeter nova versão de uma etapa `APROVADA`, ela
volta para `EM_ANALISE` e precisa de novo parecer do professor. O XP já concedido não é
removido, e reaprovar não credita XP de novo.

- Módulo: `jornada` (máquina de estados em `ProgressoEtapa`), `submissao` (gatilho)
- Rotas: `POST /api/jornada/etapas/{etapaId}/submissoes` e `.../submissoes/arquivos`
- **Confirma a suspeita.** É a regra 3 da seção 2 e a transição que a seção 10 do
  `CLAUDE.md` chama de *"a que mais gente esquece"*. Tem teste em `ProgressoEtapaTest`,
  mas nenhum código RF em lugar algum.

### RF71 — Aba de submissões já avaliadas na fila do professor
**PROPOSTO — confirmar com a orientadora**

Lista os pareceres que o professor autenticado já registrou, do mais recente para o mais
antigo, como contrapartida da fila de pendentes. O filtro é pelo id do token — um
professor não lista as avaliações de outro.

- Módulo: `submissao` · Rota: `GET /api/avaliacao/avaliadas` · Tela: `/professor/avaliacoes` (aba)
- **Confirma a suspeita, com ressalva.** O Javadoc marca RF26, mas RF26 descreve a fila
  de *pendentes*; o endpoint de avaliadas reaproveita o código do requisito vizinho. São
  duas capacidades distintas sob um código só.

### RF72 — Exclusão de anexo da orientação pelo professor
**PROPOSTO — confirmar com a orientadora**

O professor remove um anexo da orientação de uma fase. Apaga de verdade — tira o
vínculo, remove o metadado e apaga o conteúdo do disco. A tela confirma antes de chamar.

- Módulo: `jornada`, `arquivo`
- Rota: `DELETE /api/professor/fases/{faseId}/orientacao/anexos/{arquivoId}`
- **Ressalva:** o Javadoc marca RF10/RF13, que tratam de *publicar* a orientação. Se a
  especificação original não previa excluir anexo, esta é uma capacidade a mais sob um
  código emprestado. Note que `ArquivoService.remover` recusa apagar arquivo citado em
  alguma submissão — a exclusão vale só para material do professor, nunca para produção
  do aluno.

### RF73 — XP não é creditado duas vezes pela mesma conquista
**PROPOSTO — confirmar com a orientadora**

`CreditoXp` é um livro-razão: uma linha por crédito, com `UNIQUE (jornada_id, origem,
origem_id)`. É essa restrição que garante que reaprovar uma etapa (ver RF70) não credite
XP de novo — a garantia fica do lado de quem concede, e não na confiança de que o evento
só será publicado uma vez.

- Módulo: `gamificacao` · Migration `V11` · Sem rota (reage a evento)
- RF14 e RF33 cobrem *conceder* XP; a idempotência não tem código.
- **Possível RNF.** É decisão do ADR-005, e a alternativa descartada está registrada lá.

### RF74 — Arquivo de produção do aluno só é baixado por quem tem direito
**PROPOSTO — confirmar com a orientadora**

O mesmo endpoint de download serve anexo de orientação (material de curso, qualquer
autenticado baixa) e produção privada do aluno. `ArquivoService.podeSerBaixadoPor` é o
ponto único que decide: sem ele, um aluno baixaria o PDF de outro só trocando o UUID da
URL.

- Módulo: `arquivo` · Rota: `GET /api/arquivos/{arquivoId}`
- O Javadoc marca RF10/RF13/RF20, que descrevem *baixar*, não *quem pode baixar*.
- **Possível RNF.** É a regra 6 da seção 2 aplicada a um caso concreto.

---

## Parte 3 — Suspeitas levantadas: veredito

| # | Suspeita | Veredito |
|---|---|---|
| 1 | Orientação da fase com texto e anexos, publicada pelo professor | ❌ **Refutada.** Tem RF10 e RF13 no Javadoc dos quatro endpoints. Ressalva: a *exclusão* de anexo reaproveita esses códigos — ver RF72. |
| 2 | Histórico versionado de submissões, com "valor do momento" | ✅ **Confirmada.** Nenhum RF no Javadoc. RF25 é citado para isso em `estado-da-implementacao.md` e no exemplo do `CLAUDE.md`, mas nunca no código. → RF69 |
| 3 | Reabertura de etapa já aprovada, exigindo nova aprovação | ✅ **Confirmada.** Implementada e testada, sem RF em lugar nenhum. → RF70 |
| 4 | Upload de artigos de referência pelo aluno | ❌ **Refutada.** RF20, nos dois endpoints (subir arquivo e submeter os ids) e no download. |
| 5 | Editor de texto rico para produção acadêmica | ❌ **Refutada.** RF21 (limites da etapa), RF22 (editor e contador) e RF23 (dicas), citados no frontend. Ressalva: nenhum Javadoc de *controller* cita RF21/RF22 — a validação do Delta no backend (`ConteudoRico`) está sem código. |
| 6 | Geração do artigo final em LaTeX | ❌ **Refutada — não está implementado.** O módulo `artigo` tem só `package-info.java`; não há código de produção, endpoint nem tela. O assunto está investigado no ADR-001, com status *proposto*. Não entra nem na Parte 1 nem na Parte 2. |
| 7 | Aba de submissões já avaliadas na fila do professor | ✅ **Confirmada, com ressalva.** Existe e funciona, mas sob o RF26 do endpoint de pendentes. → RF71 |
| 8 | Notificação de subida de nível | ❌ **Refutada.** RF36, tanto na leitura (junto das conquistas) quanto no endpoint que marca como lida. |

---

## Parte 4 — Requisitos novos vindos da orientação

Pedidos feitos nas reuniões de orientação. Diferente da Parte 2, estes **não precisam
de confirmação**, porque vieram da própria orientadora. Mas ainda **não têm código**.
Cada um aponta para a issue que o implementa.

### RF75 — Matrícula de alunos sem turma a partir de uma lista
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0077

O professor deve visualizar os alunos cadastrados sem turma e matriculá-los na turma
selecionada, sem precisar saber o e-mail do aluno. "Sem turma" é não ter matrícula
ATIVA, o que inclui quem já foi desmatriculado.

- Módulo: `turma` (lista de alunos via `IdentidadeFacade`)
- Substitui a matrícula por e-mail em `/professor/turmas`

### RF76 — Cadastro de benefícios por fase pelo professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0080

O professor cadastra benefícios (título, descrição e anexo opcional) que os alunos dele
ganham ao concluir uma fase. O benefício pertence ao professor e vale para todas as
turmas dele. O professor pode desativar e reativar (decisão de 28/09/2026). Depois da
primeira concessão (JC0081), não pode mais ser editado nem apagado, só desativado.

- Módulo: `gamificacao` (ADR-009), tabela `gam_beneficio` · Rotas em
  `/api/professor/beneficios` (listar, criar, editar, desativar, reativar, excluir, anexo)
  · Tela `/professor/beneficios`
- Anexo PDF, PNG ou JPEG, com origem `ANEXO_BENEFICIO` no módulo `arquivo`
- No código o nome é **Benefício**, porque "Recompensa" no glossário já é XP, emblema e nível

### RF77 — Concessão de benefícios ao concluir a fase
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0081

Ao concluir uma fase pela primeira vez, o aluno recebe os benefícios ativos do professor
dele para aquela fase. Não é retroativo: vale a data da primeira conclusão. O benefício
não é retirado se a fase for reaberta (mesma lógica da regra 3 para o XP). A introdução
da fase mostra os benefícios disponíveis, o que complementa o RF13.

- Módulo: `gamificacao`, escutando `FaseConcluidaEvent`; tabela `gam_beneficio_concedido`.
  A primeira conclusão é a que gera o crédito de XP da fase (ADR-009 §5a)
- Rotas: `GET /api/gamificacao/fases/{faseId}/beneficios` (introdução da fase) e o campo
  `beneficios` de `GET /api/gamificacao/conquistas`
- Benefício já concedido só pode ser desativado (409 ao editar, apagar ou trocar o anexo)

### RF78 — Registro de uso do benefício pelo professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0082

O professor dono do benefício marca que o aluno já o utilizou. A marcação pode ser
desfeita, e o desfazer também fica registrado.

- Módulo: `gamificacao`; estado em `gam_beneficio_concedido`, histórico em
  `gam_uso_de_beneficio` (ADR-009 §5b)
- Rotas: `GET /api/professor/beneficios/{id}/concessoes` e `POST`/`DELETE`
  `/api/professor/beneficios/{id}/concessoes/{concessaoId}/uso`
- Só o dono do benefício que ainda ensina o aluno marca (403 caso contrário)

### RF79 — Central de notificações dentro do sistema
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0043

Aluno e professor têm um sino com contador de não lidas, um painel com as mais recentes
e a página `/notificacoes` com a lista completa. Clicar numa notificação marca como lida
e leva ao destino. Só dentro do sistema, sem e-mail. É o canal que atende o RF29
(aviso de avaliação) e, com a JC0086, o RF36 (subida de nível).

- Módulo: `notificacao` (ADR-010), que só escuta eventos · Rotas: `GET /api/notificacoes`,
  `GET /api/notificacoes/nao-lidas`, `POST /api/notificacoes/{id}/lida`,
  `POST /api/notificacoes/lidas`

### RF80 — Aviso ao professor quando o aluno envia uma entrega
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0083

Toda submissão, em qualquer versão, notifica o professor da turma ativa do aluno.

- Módulos: `submissao` publica `SubmissaoRegistradaEvent`; `notificacao` grava o aviso
  `ENTREGA_RECEBIDA` ("{Aluno} enviou a versão {N} de {etapa}."), com link para
  `/professor/avaliacoes/{submissaoId}`. O professor vem de `TurmaFacade.professorDoAluno`.

### RF81 — Aviso ao aluno quando é matriculado numa turma
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0084

Matrícula e rematrícula notificam o aluno de que a jornada está liberada.

- Módulos: `turma` publica `MatriculaRealizadaEvent`; `notificacao` grava o aviso
  `MATRICULA_REALIZADA` ("Sua matrícula na turma {código} está ativa. Sua jornada já está
  liberada."), com link para `/aluno/dashboard`. A origem é o `eventoId`, para a
  rematrícula gerar aviso novo (ADR-010 §7).

### RF82 — Aviso ao aluno quando ganha um benefício
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0085

Cada benefício concedido (RF77) gera uma notificação para o aluno.

- Módulos: `gamificacao` publica `BeneficioConcedidoEvent` a cada concessão; `notificacao`
  grava o aviso `BENEFICIO_CONCEDIDO` ("Benefício conquistado: {título}" / "Você ganhou
  este benefício ao concluir a fase {fase}. Veja como usar em Conquistas."), com link para
  `/aluno/conquistas`. A origem é a concessão, única por aluno e benefício.

### RF83 — Telefone de WhatsApp do professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0087

O professor pode cadastrar, alterar e remover um número de WhatsApp no perfil. É
opcional e só chega ao aluno dentro do link de um benefício que ele ganhou (RF84).

- Módulo: `identidade`; coluna `idt_usuario.telefone_whatsapp` (V30), só dígitos com o 55
- Só números do Brasil (decisão de 28/09/2026): DDD sem zero, 8 ou 9 dígitos, celular
  com 9 na frente (`TelefoneWhatsapp`)
- Rotas: `GET`/`PUT`/`DELETE /api/usuarios/eu/whatsapp`, só PROFESSOR. O telefone não
  entra no `UsuarioDTO`: outros módulos o pedem por `IdentidadeFacade.obterTelefoneWhatsapp`
- Tela: cartão "WhatsApp" em Configurações, só para professor

### RF84 — Resgate de benefício pelo WhatsApp
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0088

No benefício marcado para resgate pelo WhatsApp, o aluno tem um botão que abre o
WhatsApp do professor com uma mensagem padrão já escrita (link `wa.me`). O sistema
prepara a mensagem; quem envia é o aluno.

- Módulo: `gamificacao` (ADR-009 §5c): coluna `gam_beneficio.resgate_por_whatsapp` (V31),
  link montado por `LinkWhatsapp` com o telefone do dono do benefício
  (`IdentidadeFacade.obterTelefoneWhatsapp`)
- Rotas: `POST`/`DELETE /api/professor/beneficios/{id}/resgate-por-whatsapp` (pode mudar
  sempre; ligar exige telefone) e o campo `linkWhatsapp` em `GET /api/gamificacao/conquistas`
- Tela: caixa "Resgatar pelo WhatsApp" no cartão do benefício (professor) e botão "Agendar
  pelo WhatsApp" em Conquistas (aluno)

### RF85 — Etapas de Resumo e Conclusão na Fase 5
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0039

A Fase 5 tem as etapas "Resumo" (500 a 1.500 caracteres) e "Conclusão" (1.000 a 6.000
caracteres), escritas no editor rico e avaliadas pelo professor como as demais.

- Módulo: `jornada` (catálogo) e `submissao`

### RF86 — Edição final do artigo completo
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0066

O sistema monta o artigo completo a partir do valor do momento de cada seção (Título,
Resumo, Introdução, Fundamentação, Metodologia, Resultados e Conclusão). O aluno ajusta
cada seção e encaminha o resultado final para avaliação. Os ajustes ficam só no artigo
final; as submissões das fases anteriores não mudam.

- Módulo: `artigo` e `submissao` (ADR-014). **Implementado em 24/10/2026** — ver a
  tabela 1.1. A ordem das seções segue a da exportação; a definitiva é dúvida em aberto
  com a orientadora (JC0093).

---

## Como manter este arquivo

1. Endpoint novo que atende requisito documentado leva o código no Javadoc (seção 6 do
   `CLAUDE.md`) **e** entra na tabela 1.1.
2. Item da Parte 2 que a orientadora confirmar vira RF de verdade: sobe para a Parte 1,
   e o código vai para o Javadoc do controller.
3. Item da Parte 2 que a orientadora identificar como RF já existente na especificação:
   troque o número proposto pelo real, anote no Javadoc e remova da Parte 2.
4. Item da Parte 4, quando implementado, sobe para a Parte 1 e o código vai para o
   Javadoc do controller.
