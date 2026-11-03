# Backlog retroativo — Jornada Científica

Este documento reconstrói a evolução da Jornada Científica a partir de requisitos originais, modelagem, protótipos, ADRs, código, testes, migrations e histórico do repositório.

O objetivo não é afirmar que este backlog existia desde o primeiro commit, mas produzir uma sequência rastreável e defensável do trabalho realizado, das decisões tomadas e das capacidades ainda pendentes.

## 1. Convenções

### Identificador canônico

Todas as tarefas usam `JC0001`, `JC0002`, ... O número interno do GitHub (`#12`, `#86` etc.) não representa a ordem histórica.

O identificador `JCxxxx` é estável e não deve ser reutilizado ou renumerado depois da publicação da issue.

### Títulos

O título descreve uma **funcionalidade, capacidade, decisão ou entrega**. Prefixos como `feat:`, `fix:`, `docs:` e `chore:` ficam restritos a commits e branches.

### Situações

- `CONCLUIDO`: há evidência suficiente no código, testes, migrations, documentação ou histórico.
- `DECISAO`: decisão arquitetural/modelagem já tomada e sustentada por ADR ou implementação.
- `DOCUMENTACAO`: artefato histórico/documental aguardando integração/revisão.
- `PARCIAL`: parte relevante existe, mas falta concluir o comportamento ou comprovar o requisito.
- `PENDENTE`: trabalho ainda não implementado.

### Como interpretar as fontes

1. **Requisitos originais**: o que foi especificado inicialmente.
2. **Diagramas e protótipos**: como domínio e UX foram concebidos.
3. **ADRs**: decisões técnicas adotadas durante a evolução.
4. **Código, testes e migrations**: comportamento efetivamente implementado.
5. **Estado da implementação**: retrato documental de um ponto específico no tempo.

Uma divergência entre fontes é parte da evolução do projeto e deve ser registrada, não apagada silenciosamente.

## 2. Sequência canônica

| ID | GitHub | Situação | Entrega |
|---|---:|---|---|
| JC0001 | #12 | CONCLUIDO | Visão do produto, atores e objetivos da Jornada Científica |
| JC0002 | #13 | DOCUMENTACAO | Requisitos funcionais e não funcionais da versão inicial |
| JC0003 | #14 | DOCUMENTACAO | Modelagem inicial e diagramas do sistema |
| JC0004 | #15 | DOCUMENTACAO | Protótipos e fluxos de experiência do usuário |
| JC0005 | #16 | DECISAO / revisão | Arquitetura do backend em monólito modular |
| JC0006 | #17 | CONCLUIDO | Estrutura base do projeto e ambiente local |
| JC0007 | #18 | CONCLUIDO | Autenticação, sessão e controle de acesso por perfil |
| JC0008 | #19 | CONCLUIDO | Contratos públicos e comunicação entre módulos |
| JC0009 | #20 | CONCLUIDO | Catálogo configurável de fases e etapas |
| JC0010 | #21 | CONCLUIDO | Trilha de aprendizagem e progressão do aluno |
| JC0011 | #22 | CONCLUIDO | Orientações do professor por fase |
| JC0012 | #23 | CONCLUIDO | Submissões versionadas e histórico de produções |
| JC0013 | #24 | CONCLUIDO | Avaliação do professor e regra de valor do momento |
| JC0014 | #25 | CONCLUIDO | Gestão e proteção de arquivos acadêmicos |
| JC0015 | #26 | CONCLUIDO | Fluxo da Fase 1 para aluno e professor |
| JC0016 | #27 | CONCLUIDO | Experiência completa da Fase 1 no frontend |
| JC0017 | #28 | CONCLUIDO | Ambiente de demonstração e reset reproduzível |
| JC0018 | #29 | CONCLUIDO | Múltiplos anexos nas orientações das fases |
| JC0019 | #30 | CONCLUIDO | Fase 1 — Aprendiz de Título |
| JC0020 | #31 | CONCLUIDO | Histórico de avaliações em formato de conversa |
| JC0021 | #32 | DECISAO | Estratégia de integração das missões com RPG Paper Maker |
| JC0022 | #33 | CONCLUIDO | Cadastro público de alunos |
| JC0023 | #34 | CONCLUIDO | Artigos de referência em PDF na Fase 2 |
| JC0024 | #35 | CONCLUIDO | Fase 2 — Introdução e Fundamentação Teórica |
| JC0025 | #36 | CONCLUIDO / DECISAO | Produção de texto rico para Introdução e Fundamentação Teórica |
| JC0026 | #37 | CONCLUIDO / DECISAO | XP, níveis, emblemas e conquistas do aluno |
| JC0027 | #38 | DECISAO | Estratégia de geração e exportação do artigo final |
| JC0028 | #39 | CONCLUIDO | Rastreabilidade entre requisitos e funcionalidades implementadas |
| JC0029 | #40 | DECISAO | Regras de matrícula e responsabilidade de avaliação |
| JC0030 | #41 | CONCLUIDO | Turmas, matrículas e vínculo entre professor e aluno |
| JC0031 | #42 | CONCLUIDO | Proteção de avaliações e arquivos pelo vínculo professor-aluno |
| JC0032 | #43 | CONCLUIDO | Gestão de turmas e experiência do aluno sem turma |
| JC0033 | #44 | DOCUMENTACAO | Guia operacional para agentes e automações do repositório |
| JC0034 | #45 | DOCUMENTACAO | Backlog histórico e rastreabilidade do projeto |
| JC0035 | #46 | DOCUMENTACAO | Padrão de criação e descrição das issues |
| JC0036 | #47 | PENDENTE | Missões interativas com RPG Paper Maker |
| JC0037 | #48 | PENDENTE | Fase 3 — Arquiteto de Metodologia |
| JC0038 | #49 | PENDENTE | Fase 4 — Mestre de Resultados |
| JC0039 | #50 | PENDENTE | Fase 5 — Resumo e Conclusão |
| JC0040 | #51 | PENDENTE | Biblioteca de materiais de apoio |
| JC0041 | #52 | PENDENTE | Comunidade e fórum de discussões |
| JC0042 | #53 | CONCLUIDO | Recuperação de senha e configurações da conta (a recuperação por e-mail ficou fora do escopo) |
| JC0043 | #54 | PENDENTE | Notificação ao aluno após avaliação da submissão |
| JC0044 | #55 | PARCIAL | Revisita de fases concluídas sem perda de progresso |
| JC0045 | #56 | PENDENTE | Compatibilidade com navegadores modernos |
| JC0046 | #57 | PARCIAL | Responsividade e uso em telas desktop a partir de 1280px |
| JC0047 | #58 | PENDENTE | Desempenho das transições entre telas e etapas |
| JC0048 | #59 | PENDENTE | Comunicação segura via HTTPS no ambiente implantado |
| JC0049 | #60 | PENDENTE | Capacidade para 100 usuários simultâneos |
| JC0050 | #61 | PENDENTE | Disponibilidade e monitoramento durante o período letivo |
| JC0051 | #62 | PENDENTE | Backup e restauração consistentes de banco e arquivos |
| JC0052 | #63 | PENDENTE | Publicação e organização de materiais na Biblioteca |
| JC0053 | #64 | PENDENTE | Edição, visibilidade e remoção de materiais da Biblioteca |
| JC0054 | #65 | PENDENTE | Catálogo, busca e download de materiais para o aluno |
| JC0055 | #66 | PENDENTE | Materiais recomendados de acordo com a fase atual |
| JC0056 | #67 | PENDENTE | Visualização de vídeos diretamente na Biblioteca |
| JC0057 | #68 | PENDENTE | Estatísticas de acesso aos materiais da Biblioteca |
| JC0058 | #69 | PENDENTE | Criação, listagem e leitura de postagens da Comunidade |
| JC0059 | #70 | PENDENTE | Comentários nas postagens da Comunidade |
| JC0060 | #71 | PENDENTE | Exclusão e moderação de conteúdo da Comunidade |
| JC0061 | #72 | PENDENTE | Editor, limite de conteúdo e postagens fixadas na Comunidade |
| JC0062 | #73 | FORA DO ESCOPO | Recuperação de senha por e-mail (decidido em 03/11/2026) |
| JC0063 | #74 | PENDENTE | Edição dos dados de perfil do usuário |
| JC0064 | #75 | PENDENTE | Foto de perfil do usuário |
| JC0065 | #76 | PENDENTE | Alteração de senha pelo usuário autenticado |
| JC0066 | #77 | PENDENTE | Edição final: montagem do artigo e ajustes por seção |
| JC0067 | #78 | PENDENTE | Conversão segura do texto rico para LaTeX |
| JC0068 | #79 | PENDENTE | Exportação do artigo em pacote compatível com Overleaf |
| JC0069 | #80 | PENDENTE | Submissão, avaliação e conclusão do artigo final |
| JC0070 | #81 | DOCUMENTACAO | Documentação de entrada e mapa do repositório |
| JC0071 | #82 | PARCIAL | Consistência visual e componentes compartilhados da interface |
| JC0072 | #83 | PENDENTE | Registro das escolhas e resultado das missões interativas |
| JC0073 | #84 | PARCIAL | Dicas contextuais durante a tarefa de escrita |
| JC0074 | #85 | PARCIAL | Retomar a fase em andamento pelo dashboard |
| JC0075 | #86 | CONCLUIDO | Progressão sequencial entre múltiplas produções da fase |
| JC0076 | #98 | CONCLUIDO | Desbloqueio sequencial das fases na trilha |

## 3. Evolução do projeto

### 3.1 Descoberta e definição — JC0001 a JC0004

Preserva o trabalho anterior à implementação: objetivo educacional, atores, RF/RNF, modelagem inicial, casos de uso, sequências, banco conceitual e protótipos. Esses artefatos são históricos e não devem ser apresentados como contrato da arquitetura atual.

### 3.2 Fundação técnica e arquitetural — JC0005 a JC0008

A aplicação passa a existir como Spring Boot + Angular + PostgreSQL/Flyway e adota fronteiras de monólito modular: Facades públicas, eventos Spring, ausência de imports internos entre módulos, ausência de foreign keys cruzadas e UUIDs opacos.

### 3.3 Primeira fatia vertical — JC0009 a JC0020

Entram catálogo de fases/etapas, trilha, orientações, submissões imutáveis, avaliação humana, arquivos, frontend da Fase 1, ambiente de demonstração e histórico de avaliações. `JC0019` consolida a Fase 1 ponta a ponta.

### 3.4 Fase 2 e decisões de evolução — JC0021 a JC0029

O projeto adiciona integração investigativa com RPG Paper Maker, cadastro público, arquivos como produção, texto rico/Delta, gamificação, estratégia de exportação e vínculo professor-aluno.

A auditoria final mostrou que as capacidades individuais da Fase 2 existiam, mas a navegação não percorria as três produções de forma sequencial. Por isso `JC0024` foi reaberta como `PARCIAL`.

`JC0075` resolveu essa parte: a sequência entre as produções passou a viver em `SequenciaDeEtapas`, a etapa seguinte libera quando a anterior é enviada e o envio fora de ordem é recusado com `409 ETAPA_BLOQUEADA`. Restava a Fase 2 estar inalcançável pelo mapa, porque o desbloqueio entre fases nunca tinha sido implementado — e isso virou `JC0076`, que entregou a regra em `DesbloqueioDeFases`.

Com as duas, os dois motivos que sustentavam a reabertura de `JC0024` deixaram de existir: a Fase 2 abre pelo mapa quando a Fase 1 é concluída e percorre as três produções em ordem. Na reavaliação, `JC0024` fechou as duas pontas soltas da interface: o resultado passou a oferecer a produção seguinte logo após o envio (e não só após a aprovação), e a medalha exibida passou a ser a da própria fase, com a mensagem de fase concluída e fase seguinte liberada. Os testes do percurso completo e do limite máximo de PDFs completaram os critérios. A issue está concluída.

### 3.5 Turmas e autorização real — JC0030 a JC0032

Turma/matrícula passam a ser fonte de verdade do vínculo. Fila de avaliação, download e jornada passam a respeitar o professor responsável e o estado de aluno sem turma.

### 3.6 Governança e documentação — JC0033 a JC0035 e JC0070

Inclui `AGENTS.md`, backlog canônico, templates de issue, README principal e mapa da documentação.

### 3.7 Funcionalidades macro pendentes — JC0036 a JC0042

Reúne missão real, Fases 3–5, Biblioteca, Comunidade e conta/configurações. As iniciativas maiores foram decompostas em tarefas menores para implementação revisável.

### 3.8 Lacunas funcionais e RNFs — JC0043 a JC0051 e JC0071 a JC0076

Inclui notificação após avaliação, revisita, compatibilidade de navegador, responsividade, desempenho, HTTPS, carga, disponibilidade, backup/restore, consistência visual, resultado das missões, dicas contextuais, ação de continuar, progressão entre múltiplas produções (`JC0075`, concluída) e desbloqueio entre fases (`JC0076`).

### 3.9 Biblioteca — JC0052 a JC0057

`JC0040` é a iniciativa macro. As fatias são publicação/organização, administração/visibilidade, catálogo/busca/download, recomendação, vídeo e estatísticas.

### 3.10 Comunidade — JC0058 a JC0061

`JC0041` é a iniciativa macro. As fatias são postagens, comentários, moderação e editor/fixação/limites.

### 3.11 Conta — JC0062 a JC0065

`JC0042` é a iniciativa macro. As fatias são recuperação de senha, dados de perfil, foto e troca de senha autenticada.

### 3.12 Artigo final — JC0066 a JC0069

`JC0039` cobre as etapas de Resumo e Conclusão. As outras fatias são a edição final (artigo montado uma vez a partir do valor do momento e ajustado por seção, decisão da orientação de 21/09/2026), Delta → LaTeX seguro, pacote para Overleaf e submissão/avaliação/conclusão.

## 4. ADRs e backlog

| ADR | Decisão | Issues relacionadas |
|---|---|---|
| ADR-001 | Estratégia de geração/exportação LaTeX | JC0027, JC0039, JC0066–JC0069 |
| ADR-002 | RPG Paper Maker por iframe/postMessage | JC0021, JC0036, JC0072 |
| ADR-003 | Arquivos em filesystem local | JC0014, JC0051 |
| ADR-004 | Delta como formato canônico do texto rico | JC0025, JC0067 |
| ADR-005 | Gamificação como dona do XP | JC0026, JC0072 |
| ADR-006 | Turma como dona do vínculo professor-aluno | JC0029–JC0032 |
| ADR-007 | Monólito modular | JC0005 |

Nem toda tarefa técnica precisa de ADR. Um ADR é indicado quando a decisão é duradoura, possui alternativas relevantes e afeta a evolução do sistema.

## 5. Cobertura dos requisitos originais

A auditoria final cruzou RF01–RF65 e RNF01–RNF16 com o código e com as issues. Requisitos coesos permanecem agrupados em fatias verticais, mas lacunas que estavam escondidas foram explicitadas.

Exemplos de rastreabilidade:

- RF01–RF05 → JC0007, JC0022 e JC0042/JC0062–JC0065;
- RF06–RF08 → JC0026;
- RF09–RF10 e RF12–RF15 → JC0010 e fases;
- RF11 → JC0074;
- RF16–RF19 → JC0036 e JC0072;
- RF20–RF21 e RF23–RF24 → fluxo de submissão/escrita já implementado;
- RF22 → JC0073;
- RF12 → JC0010 e JC0076;
- RF25 → JC0075 e JC0024 (concluídas);
- RF26–RF32 → JC0012, JC0013, JC0020 e JC0043;
- RF33–RF36 → JC0026;
- RF37–RF41 e RF50–RF56 → JC0040 e JC0052–JC0057;
- RF42–RF47 e RF61–RF65 → JC0041 e JC0058–JC0061;
- RF48 e RF57–RF60 → JC0042 e JC0062–JC0065;
- RF49 → JC0044;
- RNF01 → JC0071;
- RNF02–RNF03 → fluxos/steppers e feedback já implementados, com validação visual em JC0071;
- RNF04 → JC0036;
- RNF05 → JC0047;
- RNF06 → JC0052;
- RNF07–RNF08 e RNF10 → JC0007;
- RNF09 → JC0048;
- RNF11 → JC0045;
- RNF12 → JC0046;
- RNF13 → JC0005/ADR-007;
- RNF14 → JC0009 e JC0073;
- RNF15 → JC0050;
- RNF16 → JC0049.

## 6. Critério para fechar uma issue histórica

Uma issue retroativa só deve ficar `completed` quando existir evidência suficiente para seus critérios: código/testes, migration, ADR, commit/PR ou artefato histórico adequado ao tipo de tarefa.

Requisito ou protótipo isolado não é evidência de implementação.

A reabertura de `JC0024` durante esta reconstrução foi intencional: os componentes técnicos da Fase 2 existiam, mas chamar a fase inteira de concluída seria impreciso enquanto a navegação ficasse presa à primeira etapa (`JC0075`) e o aluno não chegasse à fase pelo mapa (`JC0076`). Com as duas entregues, o critério desta seção passou a ser atendido e a issue foi concluída.

## 7. Novas issues

Novas tarefas continuam após `JC0076`.

Histórias funcionais usam `Como / Quero / Para` quando isso expressa valor de usuário. Tarefas técnicas, ADRs, modelagens e validações de RNF usam objetivo/contexto/entregáveis sem forçar uma história artificial.

Toda issue deve incluir, quando aplicável:

- situação;
- contexto;
- RF/RNF relacionados;
- escopo e fora de escopo;
- critérios de aceitação verificáveis;
- critérios/cenários de teste;
- dependências;
- referências a protótipos, ADRs, código, migrations ou commits.

## 8. Atualização deste documento

Atualize este índice quando uma issue for concluída, surgir uma nova decisão arquitetural, um requisito original for formalmente alterado, uma nova capacidade entrar no backlog ou uma divergência relevante entre documentação e código for identificada.

A sequência `JCxxxx` permanece estável; não renumerar tarefas antigas para acompanhar o número interno do GitHub.