# Inventário dos protótipos — Jornada Científica

Este documento registra os artefatos de prototipação fornecidos para o TCC. Eles representam intenção de produto e UX em um momento do projeto; não substituem requisitos, ADRs nem o comportamento atual do código.

## 1. Autenticação e conta

- `tela_login.pdf`
- `tela_cadastro.png`
- `Recuperação de Senha - Solicitar.pdf`
- `Recuperação de Senha - Confirmado.pdf`
- `Configurações da Conta - Jornada Científica.pdf`

### Fluxos relacionados

- cadastro de aluno;
- login;
- recuperação de senha;
- logout;
- gestão de dados da conta.

### Requisitos relacionados

RF01–RF04, RF48, RF57–RF60.

## 2. Dashboard, módulos e conquistas

- `hub_central.pdf`
- `tela_modulos.pdf`
- `tela_conquistas.pdf`
- `MEDALHAS.pdf`

### Intenção observada

O Hub Central apresenta a trilha das fases, estados concluído/em progresso/bloqueado, progresso da fase atual, ação de continuar, nível, XP e quantidade de medalhas. A navegação lateral contempla Dashboard, Módulos, Conquistas, Biblioteca, Comunidade, Configurações e Sair.

### Requisitos relacionados

RF05–RF12, RF35, RF49 e RNF01–RNF03.

## 3. Fase 1 — Aprendiz de Título

- `Introdução - Aprendiz de Título.png`
- `Missão Interativa - Aprendiz de Título.png`
- `Tarefa - Aprendiz de Título.png`
- `Feedback - Aprendiz de Título.png`

### Fluxo prototipado

Introdução → missão → tarefa de título → feedback do professor.

## 4. Fase 2 — Especialista em Introdução e Fundamentação Teórica

- `Introdução - Fase 2 - Especialista em Introdução.pdf`
- `Missão Interativa - Especialista Introdução Fundamentacao Teorica.pdf`
- `Tarefa - Fase 2_ Especialista em Introdução.pdf`
- `Feedback - Fase 2_ Especialista em Introdução.pdf`

### Fluxo prototipado

Introdução → missão → produção de conteúdo da fase → feedback.

No sistema atual, esta fase evoluiu para incluir artigos de referência em PDF, Introdução e Fundamentação Teórica como etapas distintas.

## 5. Fase 3 — Arquiteto de Metodologia

O nome da fase mudou na reunião de orientação de 23/09/2026 (antes: "Mestre em
Metodologia"). Os arquivos abaixo mantêm o nome antigo porque são os PDFs exportados do
Figma na época.

- `Introdução - Fase 3 - Mestre em Metodologia.pdf`
- `Missão Interativa - Mestre em Metodologia.pdf`
- `Tarefa - Mestre em Metodologia.pdf`
- `Feedback - Mestre em Metodologia.pdf`

### Intenção observada

A introdução apresenta o stepper `Jogar Missão → Escrever a Metodologia → Receber Feedback`, explica a importância da metodologia, informa tempo estimado e recompensa da fase e associa emblema específico à conclusão.

### Situação atual

A fase existe no catálogo/trilha, mas ainda não possui implementação funcional completa das etapas.

## 6. Fase 4 — Mestre de Resultados

O nome e a entrega da fase mudaram na reunião de orientação de 23/09/2026 (antes:
"Arquiteto de Testes", com a estrutura completa do artigo; agora: a seção de
Resultados). Os arquivos abaixo mantêm o nome antigo porque são os PDFs exportados do
Figma na época.

- `Introdução - Fase 4 - Arquiteto de Testes.pdf`
- `Missão Interativa - Arquiteto de Testes.pdf`
- `Tarefa - Fase 4_ Arquiteto de Testes.pdf`
- `Feedback - Fase 4_ Arquiteto de Testes.pdf`

> Observação histórica: até 23/09/2026 o nome oficial era "Arquiteto de Testes", confirmado no material do professor. Versões anteriores da documentação e do código usavam "Arquiteto de Teses"; a nomenclatura foi padronizada.

## 7. Fase 5 — O Criador de Artigos

- `Introdução - Fase 5_ O Criador de Artigos.pdf`
- `Missão Interativa - Criador de artigos.pdf`
- `Submissão do Artigo - Fase 5_ O Criador de Artigos.pdf`
- `Conclusão - Fase 5_ O Criador de Artigos.pdf`

### Intenção observada

A fase final concentra montagem/submissão do artigo e uma conclusão própria da jornada. A estratégia técnica de geração/exportação do artigo é tratada separadamente no ADR-001.

## 8. Avaliação do professor

- `avaliar_submissoes_professor.pdf`

### Intenção observada

O protótipo mostra:

- lista de submissões com filtro por fase e estado;
- seleção de aluno/submissão;
- visualização da tarefa solicitada;
- visualização da resposta do aluno;
- decisão entre `Aprovada` e `Solicitar Revisão`;
- campo de feedback construtivo com contador;
- ação de enviar avaliação.

### Requisitos relacionados

RF26–RF28, com reflexos em RF29–RF32.

## 9. Biblioteca

- `Biblioteca - Visão do Aluno.pdf`
- `Biblioteca - Visão do Professor.pdf`

### Requisitos relacionados

RF37–RF41 e RF50–RF56.

### Situação atual

O módulo de biblioteca ainda não possui implementação funcional de produção; o protótipo deve orientar backlog futuro, não ser tratado como tela já existente.

## 10. Comunidade

- `Fórum de Listagem - Comunidade.pdf`
- `Nova Postagem - Comunidade.pdf`
- `Postagem Individual - Comunidade.pdf`

### Requisitos relacionados

RF42–RF47 e RF61–RF65.

### Situação atual

O módulo `comunidade` ainda não possui implementação funcional de produção.

## 11. Outros artefatos do pacote

O pacote também contém arquivos com nomes genéricos (`image 5.pdf`, `image 6.pdf`, `image 7.pdf`, `image 8.pdf`, `screen 1.pdf`–`screen 5.pdf`, `Rectangle 1.pdf`). Eles devem ser classificados visualmente antes de virarem referência normativa em uma issue.

## 12. Regras para uso dos protótipos nas issues

1. Protótipo serve para explicar intenção de UX e fluxo.
2. Requisito original define a capacidade esperada.
3. ADR define decisão arquitetural vigente.
4. Código e testes representam o comportamento implementado.
5. Se houver conflito, a issue deve registrar explicitamente a diferença em vez de escolher uma fonte em silêncio.
6. Uma issue pode citar múltiplos protótipos quando eles formam uma única fatia vertical.
7. Fases devem ser tratadas como jornadas completas de introdução, missão, produção, avaliação e recompensa, não apenas como telas isoladas.