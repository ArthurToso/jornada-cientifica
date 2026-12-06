# Jornada Científica

Plataforma web gamificada para apoiar estudantes de graduação na escrita de artigos
científicos, desenvolvida como Trabalho de Conclusão de Curso em Tecnologia em Análise e
Desenvolvimento de Sistemas (TADS/UFPR).

> **Para instalar e configurar o sistema, siga o [`LEIA-ME.md`](LEIA-ME.md).**

## O que o sistema faz

O aluno escreve o próprio artigo ao longo de uma jornada em cinco fases:

| Fase | Nome | Produção do aluno |
|---|---|---|
| 1 | Aprendiz de Título | título do artigo |
| 2 | Especialista em Introdução e Fundamentação Teórica | artigos de referência em PDF, Introdução e Fundamentação |
| 3 | Arquiteto de Metodologia | Metodologia |
| 4 | Mestre de Resultados | Resultados |
| 5 | O Criador de Artigos | Resumo, Conclusão e edição final do artigo, exportado em LaTeX para o Overleaf |

Em cada fase o aluno lê a orientação do professor, pode assistir ao trecho da fase no
vídeo narrativo da jornada e envia as produções escritas. **Toda produção é avaliada por
um professor**, que aprova ou pede revisão com um comentário; não há correção automática.
Cada envio gera uma nova versão, e nenhuma versão ou parecer é apagado.

Por cima desse fluxo fica a gamificação: XP, níveis, emblemas, uma frase que se completa
ao longo das fases e benefícios oferecidos pelo professor, concedidos só quando uma etapa
é aprovada. O sistema tem ainda biblioteca de materiais de apoio, fórum por fase e
central de notificações.

## Situação

Dos 82 requisitos funcionais documentados, 79 estão atendidos. Os três restantes ficaram
fora da entrega: a recuperação de senha por e-mail (RF03), que depende de um servidor de
e-mail, e o jogo (RF16 e RF18), substituído pelo vídeo narrativo. A versão entregue roda
localmente; o que falta para implantar em servidor está no `LEIA-ME.md` (seção 10) e no
manual de implantação. O retrato detalhado está em [`docs/requisitos.md`](docs/requisitos.md).

## Tecnologias

| Parte | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 3.5 (Web, Data JPA, Security com JWT, Bean Validation), Flyway, Maven |
| Frontend | Angular 20 (componentes standalone e signals), TypeScript 5.9, Quill 2 com ngx-quill, SCSS com tokens próprios sobre o CSS base do Bootstrap 5 |
| Banco | PostgreSQL 16, em container Docker |
| Arquivos | PDFs e anexos no sistema de arquivos; o banco guarda só o caminho |

## Arquitetura

O backend é um **monólito modular**: cada pasta em
`backend/src/main/java/br/ufpr/jornadacientifica/` é um módulo (`identidade`, `turma`,
`jornada`, `submissao`, `arquivo`, `gamificacao`, `artigo`, `biblioteca`, `comunidade`,
`notificacao`, além de `comum`).

- Um módulo não importa as classes internas de outro.
- A comunicação síncrona passa pela fachada pública de cada módulo (`*Facade`), trocando DTOs.
- A comunicação assíncrona usa eventos de domínio do Spring: por exemplo, a aprovação de
  uma submissão publica um evento, e a gamificação reage concedendo o XP.
- Não há chave estrangeira entre tabelas de módulos diferentes.
- O schema evolui só por migrations Flyway.

As decisões de arquitetura estão registradas em [`docs/decisoes/`](docs/decisoes).

## Estrutura do repositório

| Pasta ou arquivo | Conteúdo |
|---|---|
| `backend/` | API em Spring Boot |
| `frontend/` | aplicação Angular; os vídeos das missões ficam em `frontend/public/videos/` |
| `docs/` | documentação do TCC (mapa em [`docs/README.md`](docs/README.md)) |
| `video-tcc/` | roteiro, personagens e materiais de produção do vídeo narrativo |
| `docker-compose.yml` | banco PostgreSQL para uso local |
| `subir.ps1` | sobe banco, backend e frontend de uma vez (Windows) |
| `reset-demo.*`, `backup.*`, `restaurar.*`, `verificar-arquivos.*` | scripts de demonstração, backup e conferência |

## Documentação

- [`LEIA-ME.md`](LEIA-ME.md): instalação e configuração
- [`docs/manual-de-implantacao.md`](docs/manual-de-implantacao.md): instalação detalhada, backup e implantação em servidor
- [`docs/manual/manual-do-usuario.md`](docs/manual/manual-do-usuario.md): uso do sistema por alunos e professores
- [`docs/documento-de-requisitos.md`](docs/documento-de-requisitos.md) e [`docs/requisitos.md`](docs/requisitos.md): requisitos e situação de cada um
- [`docs/historias-de-usuario.md`](docs/historias-de-usuario.md), [`docs/endpoints-da-api.md`](docs/endpoints-da-api.md) e [`docs/modelo-de-dados.md`](docs/modelo-de-dados.md)
- [`docs/relatorio-de-testes.md`](docs/relatorio-de-testes.md) e [`docs/processo-de-desenvolvimento.md`](docs/processo-de-desenvolvimento.md)
- [`docs/decisoes/`](docs/decisoes): registros de decisões de arquitetura (ADRs)

O projeto mudou ao longo do TCC, e alguns documentos registram a ideia original (por
exemplo, `docs/requisitos-originais-v1.1.md` e `docs/modelagem-inicial.md`). Quando eles
divergem do código, valem o código, os testes e as migrations; as decisões que levaram à
mudança estão nos ADRs.
