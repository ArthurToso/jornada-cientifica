# Backlog retroativo — Jornada Científica

Este documento reconstrói a evolução da Jornada Científica a partir de cinco tipos de evidência: requisitos originais, diagramas/modelagem, protótipos, ADRs e implementação real no repositório.

O objetivo não é fingir que o backlog existia exatamente desta forma desde o primeiro commit. O objetivo é produzir uma sequência rastreável e defensável do trabalho realizado, das decisões tomadas e das capacidades ainda pendentes.

## 1. Regras de leitura

### Identificador canônico

Todas as tarefas usam o formato `JC0001`, `JC0002`, ...

O número do GitHub (`#24`, `#1`, etc.) é apenas o identificador interno da plataforma e não representa a ordem histórica do trabalho. O identificador `JCxxxx` é a referência funcional oficial do projeto.

### Títulos

O título descreve uma **funcionalidade, capacidade, decisão ou entrega**, nunca um nome de commit. Prefixos como `feat:`, `fix:`, `docs:` e `chore:` ficam restritos a commits e branches.

### Situações

- `CONCLUIDO`: há evidência suficiente no código, documentação ou histórico do repositório.
- `DECISAO`: decisão arquitetural/modelagem já tomada e sustentada por ADR ou implementação.
- `DOCUMENTACAO`: artefato de documentação histórica em preparação/revisão.
- `PARCIAL`: parte relevante existe, mas falta concluir o comportamento ou comprovar o requisito.
- `PENDENTE`: trabalho ainda não implementado.

### Hierarquia das fontes

As fontes respondem perguntas diferentes:

1. **Requisitos originais** — o que foi especificado inicialmente.
2. **Diagramas e protótipos** — como o produto e os fluxos foram concebidos.
3. **ADRs** — decisões técnicas/arquiteturais adotadas durante a evolução.
4. **Código, testes e migrations** — comportamento efetivamente implementado.
5. **Estado da implementação** — retrato documental de um ponto específico no tempo.

Uma divergência entre fontes deve ser registrada como evolução do projeto, não corrigida silenciosamente.

## 2. Sequência canônica das issues

| ID | GitHub | Situação | Entrega |
|---|---:|---|---|
| JC0001 | #24 | CONCLUIDO | Visão do produto, atores e objetivos da Jornada Científica |
| JC0002 | #1 | DOCUMENTACAO | Requisitos funcionais e não funcionais da versão inicial |
| JC0003 | #2 | DOCUMENTACAO | Modelagem inicial e diagramas do sistema |
| JC0004 | #3 | DOCUMENTACAO | Protótipos e fluxos de experiência do usuário |
| JC0005 | #5 | DECISAO / revisão | Arquitetura do backend em monólito modular |
| JC0006 | #6 | CONCLUIDO | Estrutura base do projeto e ambiente local |
| JC0007 | #7 | CONCLUIDO | Autenticação, sessão e controle de acesso por perfil |
| JC0008 | #25 | CONCLUIDO | Contratos públicos e comunicação entre módulos |
| JC0009 | #26 | CONCLUIDO | Catálogo configurável de fases e etapas |
| JC0010 | #8 | CONCLUIDO | Trilha de aprendizagem e progressão do aluno |
| JC0011 | #27 | CONCLUIDO | Orientações do professor por fase |
| JC0012 | #9 | CONCLUIDO | Submissões versionadas e histórico de produções |
| JC0013 | #28 | CONCLUIDO | Avaliação do professor e regra de valor do momento |
| JC0014 | #10 | CONCLUIDO | Gestão e proteção de arquivos acadêmicos |
| JC0015 | #29 | CONCLUIDO | Fluxo da Fase 1 para aluno e professor |
| JC0016 | #30 | CONCLUIDO | Experiência completa da Fase 1 no frontend |
| JC0017 | #31 | CONCLUIDO | Ambiente de demonstração e reset reproduzível |
| JC0018 | #32 | CONCLUIDO | Múltiplos anexos nas orientações das fases |
| JC0019 | #13 | CONCLUIDO | Fase 1 — Aprendiz de Título |
| JC0020 | #33 | CONCLUIDO | Histórico de avaliações em formato de conversa |
| JC0021 | #34 | DECISAO | Estratégia de integração das missões com RPG Paper Maker |
| JC0022 | #35 | CONCLUIDO | Cadastro público de alunos |
| JC0023 | #36 | CONCLUIDO | Artigos de referência em PDF na Fase 2 |
| JC0024 | #14 | CONCLUIDO | Fase 2 — Introdução e Fundamentação Teórica |
| JC0025 | #37 | CONCLUIDO / DECISAO | Produção de texto rico para Introdução e Fundamentação Teórica |
| JC0026 | #11 | CONCLUIDO / DECISAO | XP, níveis, emblemas e conquistas do aluno |
| JC0027 | #38 | DECISAO | Estratégia de geração e exportação do artigo final |
| JC0028 | #39 | CONCLUIDO | Rastreabilidade entre requisitos e funcionalidades implementadas |
| JC0029 | #40 | DECISAO | Regras de matrícula e responsabilidade de avaliação |
| JC0030 | #12 | CONCLUIDO | Turmas, matrículas e vínculo entre professor e aluno |
| JC0031 | #41 | CONCLUIDO | Proteção de avaliações e arquivos pelo vínculo professor-aluno |
| JC0032 | #42 | CONCLUIDO | Gestão de turmas e experiência do aluno sem turma |
| JC0033 | #4 | DOCUMENTACAO | Guia operacional para agentes e automações do repositório |
| JC0034 | #22 | DOCUMENTACAO | Backlog histórico e rastreabilidade do projeto |
| JC0035 | #23 | DOCUMENTACAO | Padrão de criação e descrição das issues |
| JC0036 | #15 | PENDENTE | Missões interativas com RPG Paper Maker |
| JC0037 | #16 | PENDENTE | Fase 3 — Mestre em Metodologia |
| JC0038 | #17 | PENDENTE | Fase 4 — Arquiteto de Teses |
| JC0039 | #18 | PENDENTE | Fase 5 — Criador de Artigos e exportação final |
| JC0040 | #19 | PENDENTE | Biblioteca de materiais de apoio |
| JC0041 | #20 | PENDENTE | Comunidade e fórum de discussões |
| JC0042 | #21 | PENDENTE | Recuperação de senha e configurações da conta |
| JC0043 | #43 | PENDENTE | Notificação ao aluno após avaliação da submissão |
| JC0044 | #44 | PARCIAL | Revisita de fases concluídas sem perda de progresso |
| JC0045 | #45 | PENDENTE | Compatibilidade com navegadores modernos |
| JC0046 | #46 | PARCIAL | Responsividade e uso em telas desktop a partir de 1280px |
| JC0047 | #47 | PENDENTE | Desempenho das transições entre telas e etapas |
| JC0048 | #48 | PENDENTE | Comunicação segura via HTTPS no ambiente implantado |
| JC0049 | #49 | PENDENTE | Capacidade para 100 usuários simultâneos |
| JC0050 | #50 | PENDENTE | Disponibilidade e monitoramento durante o período letivo |
| JC0051 | #51 | PENDENTE | Backup e restauração consistentes de banco e arquivos |
| JC0052 | #52 | PENDENTE | Publicação e organização de materiais na Biblioteca |
| JC0053 | #53 | PENDENTE | Edição, visibilidade e remoção de materiais da Biblioteca |
| JC0054 | #54 | PENDENTE | Catálogo, busca e download de materiais para o aluno |
| JC0055 | #55 | PENDENTE | Materiais recomendados de acordo com a fase atual |
| JC0056 | #56 | PENDENTE | Visualização de vídeos diretamente na Biblioteca |
| JC0057 | #57 | PENDENTE | Estatísticas de acesso aos materiais da Biblioteca |
| JC0058 | #58 | PENDENTE | Criação, listagem e leitura de postagens da Comunidade |
| JC0059 | #59 | PENDENTE | Comentários nas postagens da Comunidade |
| JC0060 | #60 | PENDENTE | Exclusão e moderação de conteúdo da Comunidade |
| JC0061 | #61 | PENDENTE | Editor, limite de conteúdo e postagens fixadas na Comunidade |
| JC0062 | #62 | PENDENTE | Recuperação de senha por e-mail |
| JC0063 | #63 | PENDENTE | Edição dos dados de perfil do usuário |
| JC0064 | #64 | PENDENTE | Foto de perfil do usuário |
| JC0065 | #65 | PENDENTE | Alteração de senha pelo usuário autenticado |
| JC0066 | #66 | PENDENTE | Montagem do artigo final a partir das produções da jornada |
| JC0067 | #67 | PENDENTE | Conversão segura do texto rico para LaTeX |
| JC0068 | #68 | PENDENTE | Exportação do artigo em pacote compatível com Overleaf |
| JC0069 | #69 | PENDENTE | Submissão, avaliação e conclusão do artigo final |
| JC0070 | #70 | DOCUMENTACAO | Documentação de entrada e mapa do repositório |
| JC0071 | #71 | PARCIAL | Consistência visual e componentes compartilhados da interface |
| JC0072 | #72 | PENDENTE | Registro das escolhas e resultado das missões interativas |

## 3. Blocos históricos

### 3.1 Descoberta e definição do produto — JC0001 a JC0004

Esse bloco preserva o trabalho anterior à implementação: objetivo educacional, atores, RF/RNF, modelagem inicial, casos de uso, sequências, banco conceitual e protótipos.

O material original é preservado como histórico. A implementação atual não deve ser retroativamente projetada sobre esses artefatos.

### 3.2 Fundação arquitetural e técnica — JC0005 a JC0008

A aplicação passa a existir como backend Spring Boot, frontend Angular, PostgreSQL/Flyway e monólito modular.

As fronteiras passam a ser explícitas:

- contratos públicos por Facade/DTO;
- eventos Spring para comunicação assíncrona;
- proibição de importação de camadas internas de outros módulos;
- ausência de foreign keys cruzando módulos;
- UUIDs opacos como referências externas.

A decisão formal pelo monólito modular é registrada retroativamente no ADR-007.

### 3.3 Jornada, submissão e primeira fatia vertical — JC0009 a JC0020

Esse bloco constrói a primeira jornada utilizável:

- catálogo configurável;
- trilha e estados de progressão;
- orientação do professor;
- submissão imutável/versionada;
- avaliação humana;
- arquivos;
- API e frontend da Fase 1;
- ambiente de demonstração;
- histórico em formato de conversa.

A Fase 1 (`JC0019`) representa a consolidação ponta a ponta dessas capacidades.

### 3.4 Evolução para Fase 2 e decisões de integração — JC0021 a JC0029

Entram capacidades mais ricas e decisões necessárias para o restante do TCC:

- spike/ADR de integração do RPG Paper Maker;
- cadastro público;
- múltiplos PDFs como produção de etapa;
- Fase 2 completa;
- Quill Delta como representação de texto rico;
- gamificação como dona do XP;
- estratégia de geração/exportação do artigo;
- rastreabilidade entre requisitos e implementação;
- decisão de turma como dona do vínculo professor-aluno.

### 3.5 Turmas e autorização real — JC0030 a JC0032

O vínculo professor-aluno deixa de ser apenas uma suposição e passa a ser domínio explícito:

- turma e matrícula;
- uma matrícula ativa por aluno;
- proteção da fila, avaliação e download;
- bloqueio da jornada sem turma;
- telas de gestão e estado `ALUNO_SEM_TURMA`.

### 3.6 Governança do repositório — JC0033 a JC0035 e JC0070

Esse bloco não adiciona funcionalidade de negócio. Ele torna o projeto sustentável e revisável:

- `AGENTS.md`;
- backlog histórico canônico;
- templates de issues;
- README principal e índice da documentação.

### 3.7 Próximas funcionalidades macro — JC0036 a JC0042

São as iniciativas maiores ainda pendentes:

- integração real das missões;
- Fases 3, 4 e 5;
- Biblioteca;
- Comunidade;
- Conta/configurações.

As iniciativas grandes foram decompostas em tarefas menores mais adiante no backlog.

### 3.8 Lacunas funcionais e requisitos não funcionais — JC0043 a JC0051, JC0071 e JC0072

Aqui ficam comportamentos já previstos, mas ainda não comprovados ou concluídos:

- notificação após avaliação;
- revisita de fase;
- compatibilidade entre navegadores;
- responsividade mínima;
- desempenho de transição;
- HTTPS;
- 100 usuários simultâneos;
- disponibilidade;
- backup/restore de banco + filesystem;
- consistência visual em todas as telas;
- persistência segura das escolhas/resultados das missões.

### 3.9 Biblioteca — JC0052 a JC0057

`JC0040` funciona como iniciativa macro. A implementação foi decomposta em:

- publicação/organização;
- edição/visibilidade/remoção;
- catálogo/busca/download;
- recomendações;
- vídeo embutido;
- estatísticas.

### 3.10 Comunidade — JC0058 a JC0061

`JC0041` funciona como iniciativa macro. A implementação foi decomposta em:

- postagem/listagem/detalhe;
- comentários;
- exclusão/moderação;
- editor, limite e fixação.

### 3.11 Conta do usuário — JC0062 a JC0065

`JC0042` funciona como iniciativa macro. A implementação foi decomposta em:

- recuperação de senha;
- dados de perfil;
- foto;
- alteração de senha autenticada.

### 3.12 Artigo final — JC0066 a JC0069

`JC0039` funciona como iniciativa macro. A implementação foi decomposta em:

- montagem do artigo a partir do valor do momento;
- conversão segura Delta → LaTeX;
- geração de pacote para Overleaf;
- submissão, avaliação e conclusão formal da jornada.

## 4. ADRs e relação com o backlog

| ADR | Decisão | Issue principal |
|---|---|---|
| ADR-001 | Estratégia de geração/exportação LaTeX | JC0027 / JC0039 / JC0066–JC0069 |
| ADR-002 | Integração do RPG Paper Maker por iframe/postMessage | JC0021 / JC0036 / JC0072 |
| ADR-003 | Armazenamento de arquivos em filesystem local | JC0014 / JC0051 |
| ADR-004 | Delta como formato canônico do texto rico | JC0025 / JC0067 |
| ADR-005 | Gamificação como dona do XP | JC0026 / JC0072 |
| ADR-006 | Turma como dona do vínculo professor-aluno | JC0029–JC0032 |
| ADR-007 | Monólito modular | JC0005 |

Nem toda issue arquitetural precisa gerar um ADR. Um novo ADR só deve ser criado quando a decisão for duradoura, possuir alternativas relevantes e afetar a evolução do sistema.

## 5. Cobertura dos requisitos originais

O backlog foi revisado para que todos os RF01–RF65 e RNF01–RNF16 tenham uma issue funcional, documental ou de validação relacionada.

Alguns requisitos são atendidos por uma fatia maior em vez de uma issue exclusiva. Exemplos:

- RF09–RF15 → jornada/Fases 1–5;
- RF20–RF32 → submissão, texto rico, arquivos e avaliação;
- RF33–RF36 → gamificação;
- RF37–RF56 → Biblioteca;
- RF42–RF47 e RF61–RF65 → Comunidade;
- RNF01 → JC0071;
- RNF04 → JC0036;
- RNF05 → JC0047;
- RNF09 → JC0048;
- RNF11 → JC0045;
- RNF12 → JC0046;
- RNF15 → JC0050;
- RNF16 → JC0049.

A rastreabilidade detalhada deve continuar nos corpos das issues e nos documentos de requisitos.

## 6. Critério para considerar o histórico concluído

Uma issue retroativa pode ficar fechada como `completed` quando existir evidência suficiente para sustentar seus critérios, por exemplo:

- código e testes;
- migration;
- ADR aceito;
- commit ou PR histórico;
- documentação/protótipo original quando a tarefa for documental.

Uma issue não deve ser fechada apenas porque a tela aparece no protótipo ou porque o requisito existe.

## 7. Convenção para novas issues

Novas issues devem continuar a sequência após o maior `JCxxxx` existente.

Histórias funcionais usam `Como / Quero / Para` quando isso ajuda a expressar valor de usuário. Tarefas técnicas, ADRs, modelagens e validações de RNF devem usar objetivo, contexto, entregáveis e critérios de validação sem forçar uma história artificial.

Toda issue deve conter, quando aplicável:

- situação;
- contexto;
- requisitos RF/RNF relacionados;
- escopo e fora de escopo;
- critérios de aceitação verificáveis;
- critérios/cenários de teste;
- dependências;
- referências a protótipos, ADRs, código, migrations ou commits.

## 8. Atualização do documento

Este arquivo deve ser atualizado quando:

- uma issue pendente for concluída;
- surgir nova decisão arquitetural;
- requisito original for formalmente alterado;
- nova capacidade for adicionada ao backlog;
- uma divergência relevante entre documentação e código for identificada.

A sequência `JCxxxx` deve permanecer estável depois que uma issue for publicada. Não reutilizar identificadores cancelados nem renumerar tarefas antigas apenas para refletir o número interno do GitHub.