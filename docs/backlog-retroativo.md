# Backlog retroativo — Jornada Científica

Este documento reconstrói o trabalho realizado e o trabalho ainda pendente da Jornada Científica a partir de quatro fontes: requisitos originais, diagramas/modelagem, protótipos e o estado real do repositório. O objetivo é criar um histórico coerente para geração de issues e PRs, sem apagar mudanças de direção ocorridas durante o projeto.

## 1. Como ler este backlog

Cada item deve ser classificado em uma das situações:

- `DOCUMENTACAO`: levantamento, especificação, modelagem ou prototipação histórica;
- `DECISAO`: escolha arquitetural ou de modelagem;
- `CONCLUIDO`: há implementação identificável no repositório;
- `PARCIAL`: existe parte da capacidade, mas ainda falta comportamento relevante;
- `PENDENTE`: não há implementação suficiente.

A ordem abaixo representa uma sequência plausível de evolução do projeto, e não a data exata de cada commit.

## 2. Epic 0 — Descoberta, requisitos e modelagem

### JC-0001 — Levantar atores e objetivos da plataforma
**Tipo:** DOCUMENTACAO

**Objetivo:** registrar aluno, professor e usuário autenticado como atores, além do objetivo central de ensinar escrita científica por uma jornada gamificada com avaliação humana.

**Critérios de aceitação**
- atores principais descritos;
- responsabilidades de aluno e professor diferenciadas;
- jornada acadêmica e avaliação humana registradas como contexto do sistema.

**Critérios de validação**
- conferir contra o diagrama de casos de uso e os requisitos originais.

### JC-0002 — Elaborar requisitos funcionais v1.1
**Tipo:** DOCUMENTACAO

**Objetivo:** consolidar RF01–RF65 da especificação original.

**Critérios de aceitação**
- todos os requisitos funcionais registrados com código e descrição;
- requisitos agrupáveis por fluxo/tela identificados;
- requisitos não implementados preservados como histórico, sem remoção silenciosa.

### JC-0003 — Elaborar requisitos não funcionais v1.1
**Tipo:** DOCUMENTACAO

**Objetivo:** consolidar RNF01–RNF16 da especificação original.

**Critérios de aceitação**
- usabilidade, desempenho, segurança, compatibilidade, manutenibilidade, disponibilidade e escalabilidade documentados;
- requisitos com impacto arquitetural marcados para decisão técnica posterior.

### JC-0004 — Mapear requisitos funcionais por tela
**Tipo:** DOCUMENTACAO

**Objetivo:** relacionar RFs às telas de login, cadastro, recuperação de senha, dashboard, módulos, conquistas, fases, tarefa, feedback, professor, biblioteca, comunidade e configurações.

**Critérios de aceitação**
- cada tela prototipada possui RFs relacionados;
- lacunas entre protótipo e requisito ficam explícitas.

### JC-0005 — Elaborar casos de uso de autenticação e jornada
**Tipo:** DOCUMENTACAO

**Objetivo:** documentar os casos de uso iniciais para autenticação, trilha, submissão, missão, gamificação, biblioteca e comunidade.

### JC-0006 — Elaborar modelo de dados inicial
**Tipo:** DOCUMENTACAO

**Objetivo:** registrar a modelagem relacional inicial como artefato histórico, mesmo que tenha sido substituída pela arquitetura atual.

### JC-0007 — Elaborar diagrama de classes inicial
**Tipo:** DOCUMENTACAO

**Objetivo:** documentar a primeira separação entre controllers, services e entidades para autenticação, avaliação, gamificação, fórum e biblioteca.

### JC-0008 — Elaborar diagramas de sequência iniciais
**Tipo:** DOCUMENTACAO

**Objetivo:** registrar os fluxos de login, missão interativa e submissão/avaliação como concebidos inicialmente.

## 3. Epic 1 — Prototipação e experiência do usuário

### JC-0101 — Definir identidade visual base
**Tipo:** DOCUMENTACAO

**Critérios de aceitação**
- paleta, tipografia e componentes recorrentes identificados;
- navegação lateral, cartões, barras de progresso e badges tratados como padrões visuais.

### JC-0102 — Prototipar login e cadastro
**Tipo:** DOCUMENTACAO

### JC-0103 — Prototipar recuperação de senha
**Tipo:** DOCUMENTACAO

### JC-0104 — Prototipar Hub Central
**Tipo:** DOCUMENTACAO

**Critérios de aceitação**
- trilha das fases;
- estado concluído/em progresso/bloqueado;
- nível, XP e medalhas;
- ação de continuar a fase atual.

### JC-0105 — Prototipar tela de módulos
**Tipo:** DOCUMENTACAO

### JC-0106 — Prototipar conquistas e medalhas
**Tipo:** DOCUMENTACAO

### JC-0107 — Prototipar Fase 1 — Aprendiz de Título
**Tipo:** DOCUMENTACAO

**Escopo:** introdução, missão, tarefa e feedback.

### JC-0108 — Prototipar Fase 2 — Especialista em Introdução e Fundamentação Teórica
**Tipo:** DOCUMENTACAO

### JC-0109 — Prototipar Fase 3 — Mestre em Metodologia
**Tipo:** DOCUMENTACAO

### JC-0110 — Prototipar Fase 4 — Arquiteto de Teses
**Tipo:** DOCUMENTACAO

### JC-0111 — Prototipar Fase 5 — O Criador de Artigos
**Tipo:** DOCUMENTACAO

### JC-0112 — Prototipar avaliação do professor
**Tipo:** DOCUMENTACAO

### JC-0113 — Prototipar biblioteca do aluno e do professor
**Tipo:** DOCUMENTACAO

### JC-0114 — Prototipar comunidade
**Tipo:** DOCUMENTACAO

### JC-0115 — Prototipar configurações da conta
**Tipo:** DOCUMENTACAO

## 4. Epic 2 — Fundação técnica

### JC-0201 — Estruturar repositório full stack
**Situação:** CONCLUIDO

**Critérios de aceitação**
- backend e frontend separados no mesmo repositório;
- scripts e configuração local versionados;
- documentação inicial disponível.

### JC-0202 — Inicializar backend Spring Boot
**Situação:** CONCLUIDO

**Critérios de aceitação**
- Java 21 e Spring Boot configurados;
- Maven Wrapper presente;
- Spring Web, JPA, Validation e Security configurados.

### JC-0203 — Inicializar frontend Angular
**Situação:** CONCLUIDO

**Critérios de aceitação**
- Angular standalone configurado;
- roteamento e estrutura inicial presentes;
- build e testes executáveis por npm.

### JC-0204 — Configurar PostgreSQL local com Docker Compose
**Situação:** CONCLUIDO

### JC-0205 — Adotar Flyway para evolução de schema
**Situação:** CONCLUIDO

### JC-0206 — Configurar tratamento HTTP centralizado com ProblemDetail
**Situação:** CONCLUIDO

### JC-0207 — Configurar CORS e perfis locais
**Situação:** CONCLUIDO

## 5. Epic 3 — Arquitetura modular

### JC-0301 — Definir monólito modular como arquitetura do backend
**Tipo:** DECISAO
**Situação:** CONCLUIDO / documentação retroativa recomendada

### JC-0302 — Definir Facades como fronteira síncrona entre módulos
**Tipo:** DECISAO
**Situação:** CONCLUIDO

### JC-0303 — Definir eventos Spring para comunicação assíncrona
**Tipo:** DECISAO
**Situação:** CONCLUIDO

### JC-0304 — Proibir foreign keys entre módulos
**Tipo:** DECISAO
**Situação:** CONCLUIDO

### JC-0305 — Padronizar prefixos de tabela por módulo
**Tipo:** DECISAO
**Situação:** CONCLUIDO

### JC-0306 — Padronizar DTOs e entidades de domínio
**Tipo:** DECISAO
**Situação:** CONCLUIDO

## 6. Epic 4 — Identidade e acesso

### JC-0401 — Modelar usuário e papéis ALUNO/PROFESSOR
**Situação:** CONCLUIDO

### JC-0402 — Implementar cadastro de aluno
**Situação:** CONCLUIDO
**RF:** RF01

### JC-0403 — Implementar autenticação por e-mail e senha
**Situação:** CONCLUIDO
**RF/RNF:** RF02, RNF07, RNF08, RNF10

### JC-0404 — Implementar JWT e filtro de autenticação
**Situação:** CONCLUIDO

### JC-0405 — Implementar guards por papel no frontend
**Situação:** CONCLUIDO

### JC-0406 — Implementar recuperação de senha
**Situação:** PENDENTE
**RF:** RF03

### JC-0407 — Implementar logout no frontend
**Situação:** PARCIAL/validar comportamento atual
**RF:** RF04

### JC-0408 — Implementar configurações de conta
**Situação:** PENDENTE
**RF:** RF48, RF57–RF60

## 7. Epic 5 — Turmas e vínculo professor-aluno

### JC-0501 — Registrar decisão de `turma` como dona do vínculo
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-006

### JC-0502 — Modelar turma e matrícula
**Situação:** CONCLUIDO

### JC-0503 — Garantir no máximo uma matrícula ativa por aluno
**Situação:** CONCLUIDO

### JC-0504 — Implementar gestão de turmas pelo professor
**Situação:** CONCLUIDO

### JC-0505 — Implementar tela Minha Turma do aluno
**Situação:** CONCLUIDO

### JC-0506 — Restringir avaliação e download ao professor responsável
**Situação:** CONCLUIDO

### JC-0507 — Impedir jornada sem turma ativa
**Situação:** CONCLUIDO

## 8. Epic 6 — Jornada, fases e progressão

### JC-0601 — Modelar catálogo de fases e etapas configurável em banco
**Situação:** CONCLUIDO
**RNF:** RNF14

### JC-0602 — Modelar jornada do aluno e progresso por etapa
**Situação:** CONCLUIDO

### JC-0603 — Implementar máquina de estados da etapa
**Situação:** CONCLUIDO

### JC-0604 — Implementar trilha de aprendizado
**Situação:** CONCLUIDO
**RF:** RF09, RF10, RF12

### JC-0605 — Implementar introdução da fase e orientação do professor
**Situação:** CONCLUIDO
**RF:** RF13

### JC-0606 — Implementar anexos da orientação
**Situação:** CONCLUIDO

### JC-0607 — Implementar Fase 1 ponta a ponta
**Situação:** CONCLUIDO

### JC-0608 — Implementar Fase 2 ponta a ponta
**Situação:** CONCLUIDO

### JC-0609 — Implementar Fase 3 — Metodologia
**Situação:** PENDENTE

### JC-0610 — Implementar Fase 4 — Estrutura do artigo
**Situação:** PENDENTE

### JC-0611 — Implementar Fase 5 — Artigo final
**Situação:** PENDENTE

### JC-0612 — Implementar revisita de fase concluída
**Situação:** PARCIAL/validar fluxo atual
**RF:** RF49

## 9. Epic 7 — Submissão, histórico e avaliação

### JC-0701 — Modelar submissão imutável e versionada
**Tipo:** DECISAO + implementação
**Situação:** CONCLUIDO

### JC-0702 — Implementar submissão de texto curto
**Situação:** CONCLUIDO

### JC-0703 — Implementar submissão de texto rico
**Situação:** CONCLUIDO

### JC-0704 — Registrar Delta como formato de texto rico
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-004

### JC-0705 — Implementar upload e submissão de arquivos de referência
**Situação:** CONCLUIDO

### JC-0706 — Implementar histórico completo de versões
**Situação:** CONCLUIDO

### JC-0707 — Implementar regra de valor do momento
**Situação:** CONCLUIDO

### JC-0708 — Implementar fila de avaliação do professor
**Situação:** CONCLUIDO
**RF:** RF26

### JC-0709 — Implementar parecer aprovado/revisão necessária
**Situação:** CONCLUIDO
**RF:** RF27, RF28

### JC-0710 — Implementar reabertura de item aprovado por nova versão
**Situação:** CONCLUIDO

### JC-0711 — Implementar notificação de submissão avaliada
**Situação:** PENDENTE/PARCIAL
**RF:** RF29

## 10. Epic 8 — Arquivos

### JC-0801 — Decidir armazenamento em filesystem local
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-003

### JC-0802 — Modelar metadados e origem de arquivos
**Situação:** CONCLUIDO

### JC-0803 — Implementar upload de PDFs do aluno
**Situação:** CONCLUIDO

### JC-0804 — Implementar anexos da orientação
**Situação:** CONCLUIDO

### JC-0805 — Proteger download conforme autor e vínculo
**Situação:** CONCLUIDO

### JC-0806 — Garantir que produção do aluno não seja removida
**Situação:** CONCLUIDO

## 11. Epic 9 — Gamificação

### JC-0901 — Definir gamificação como dona do XP
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-005

### JC-0902 — Modelar livro-razão de créditos de XP
**Situação:** CONCLUIDO

### JC-0903 — Implementar níveis configuráveis
**Situação:** CONCLUIDO

### JC-0904 — Implementar emblemas por fase
**Situação:** CONCLUIDO

### JC-0905 — Conceder XP após aprovação de submissão
**Situação:** CONCLUIDO

### JC-0906 — Conceder XP/emblema ao concluir fase
**Situação:** CONCLUIDO

### JC-0907 — Implementar tela de conquistas
**Situação:** CONCLUIDO

### JC-0908 — Implementar aviso de subida de nível
**Situação:** CONCLUIDO

## 12. Epic 10 — Missão interativa

### JC-1001 — Investigar integração do RPG Paper Maker
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-002

### JC-1002 — Criar passo/tela da missão no fluxo da fase
**Situação:** CONCLUIDO

### JC-1003 — Incorporar build do RPG Paper Maker em iframe
**Situação:** PENDENTE
**RF:** RF16

### JC-1004 — Implementar estado de carregamento do player
**Situação:** PENDENTE
**RF/RNF:** RF17, RNF04

### JC-1005 — Implementar comunicação `postMessage`
**Situação:** PENDENTE

### JC-1006 — Registrar resultado das escolhas da missão
**Situação:** PENDENTE / revisar decisão de domínio
**RF:** RF18

### JC-1007 — Implementar painel de instruções da missão
**Situação:** PENDENTE
**RF:** RF19

## 13. Epic 11 — Artigo final

### JC-1101 — Investigar geração do artigo final em LaTeX
**Tipo:** DECISAO
**Situação:** CONCLUIDO — ADR-001 ainda proposto

### JC-1102 — Consolidar valor do momento das etapas no artigo
**Situação:** PENDENTE

### JC-1103 — Gerar fonte LaTeX no padrão definido
**Situação:** PENDENTE

### JC-1104 — Exportar artigo final
**Situação:** PENDENTE

## 14. Epic 12 — Biblioteca

### JC-1201 — Modelar biblioteca e metadados de material
**Situação:** PENDENTE

### JC-1202 — Upload e gestão de materiais pelo professor
**Situação:** PENDENTE
**RF:** RF37–RF39, RF53, RF56

### JC-1203 — Listagem e download de materiais pelo aluno
**Situação:** PENDENTE
**RF:** RF40, RF41

### JC-1204 — Busca e recomendação por fase
**Situação:** PENDENTE
**RF:** RF50, RF51

### JC-1205 — Visualização de vídeo na plataforma
**Situação:** PENDENTE
**RF:** RF52

### JC-1206 — Estatísticas de acesso da biblioteca
**Situação:** PENDENTE
**RF:** RF54, RF55

## 15. Epic 13 — Comunidade

### JC-1301 — Modelar postagem e comentário
**Situação:** PENDENTE

### JC-1302 — Criar postagem no fórum
**Situação:** PENDENTE
**RF:** RF42, RF62, RF63

### JC-1303 — Listar e visualizar postagens
**Situação:** PENDENTE
**RF:** RF43, RF44

### JC-1304 — Comentar em postagem
**Situação:** PENDENTE
**RF:** RF45, RF64, RF65

### JC-1305 — Excluir postagem/comentário conforme autorização
**Situação:** PENDENTE
**RF:** RF46, RF47

### JC-1306 — Fixar postagem como professor
**Situação:** PENDENTE
**RF:** RF61

## 16. Epic 14 — Qualidade, segurança e operação

### JC-1401 — Cobrir regras de domínio com testes unitários
**Situação:** CONCLUIDO / contínuo

### JC-1402 — Cobrir endpoints com WebMvcTest
**Situação:** CONCLUIDO / contínuo

### JC-1403 — Validar compatibilidade com navegadores modernos
**Situação:** PENDENTE como evidência formal
**RNF:** RNF11

### JC-1404 — Validar responsividade mínima de 1280px
**Situação:** PARCIAL
**RNF:** RNF12

### JC-1405 — Definir estratégia HTTPS para ambiente implantado
**Situação:** PENDENTE
**RNF:** RNF09

### JC-1406 — Medir transições de até 2s
**Situação:** PENDENTE como teste não funcional
**RNF:** RNF05

### JC-1407 — Validar 100 usuários simultâneos
**Situação:** PENDENTE como teste de carga
**RNF:** RNF16

### JC-1408 — Definir monitoramento de disponibilidade de 95%
**Situação:** PENDENTE como operação/deploy
**RNF:** RNF15

## 17. Epics de documentação arquitetural recomendados

As decisões abaixo existem no código/convenções, mas merecem avaliação para ADR retroativo independente:

1. adoção do monólito modular;
2. Angular como frontend final em substituição à concepção inicial em Vue;
3. PostgreSQL + Flyway como estratégia de persistência e evolução de schema;
4. JWT stateless e papéis como estratégia de autenticação/autorização;
5. submissões imutáveis e versionadas como regra estrutural de domínio;
6. UUIDs opacos e ausência de FK entre módulos;
7. Facades + eventos Spring como estratégia de integração interna.

Nem todo item precisa obrigatoriamente de ADR separado: antes de criar, verificar se a decisão já está suficientemente coberta por ADR existente ou se a justificativa é arquitetural e duradoura.

## 18. Próxima etapa para geração das issues

Antes de publicar as issues em lote:

1. validar a granularidade deste inventário;
2. cruzar cada item `CONCLUIDO` com commits/arquivos concretos;
3. converter itens funcionais para histórias `Como / Quero / Para` quando fizer sentido;
4. adicionar critérios de aceitação e cenários de teste específicos;
5. separar issues de documentação, decisão, backend, frontend e fatia vertical;
6. manter issues históricas concluídas separadas de issues realmente pendentes.