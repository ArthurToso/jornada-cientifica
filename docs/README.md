# Documentação — Jornada Científica

Este diretório reúne especificação, rastreabilidade, decisões arquiteturais e registros históricos do TCC.

Os documentos não têm todos a mesma função. Para evitar confundir uma ideia antiga com o comportamento atual, use o mapa abaixo.

## Mapa de fontes

| Fonte | Pergunta que responde | Uso recomendado |
|---|---|---|
| `requisitos-originais-v1.1.md` | O que foi especificado originalmente? | Histórico, rastreabilidade e comparação com a evolução do produto |
| `requisitos.md` | Quais requisitos/capacidades estão documentados a partir do estado atual do projeto? | Referência próxima da implementação |
| `modelagem-inicial.md` | Como domínio, dados, classes e sequências foram concebidos no início? | Histórico de modelagem e justificativa de evolução |
| `prototipos/INVENTARIO.md` | Quais telas e fluxos foram prototipados? | Referência de UX/intenção, nunca prova de implementação |
| `decisoes/ADR-*.md` | Por que uma decisão técnica foi tomada? | Arquitetura vigente e trade-offs |
| `modelo-de-dados.md` | Quais tabelas existem hoje, como se ligam e que regras o banco garante? | DER atual por módulo; regenerar pelas consultas da seção 5 quando o schema mudar |
| `documento-de-requisitos.md` | O que o sistema faz, para quem, e com quais regras? (versão de entrega do TCC) | Texto para a banca; a situação de cada requisito acompanha a matriz de `requisitos.md` |
| `manual-de-implantacao.md` | Como subir o sistema numa máquina nova, fazer backup e o que falta para um servidor? | Manual de entrega do TCC; seção 7 depende de onde o sistema vai rodar |
| `manual/manual-do-usuario.md` | Como aluno e professor usam a plataforma, tela a tela? | Manual de entrega do TCC; telas em `manual/telas/`, capturadas com dados de demonstração |
| `historias-de-usuario.md` | Quem usa o sistema, o que quer fazer e como saber que está pronto? | 44 histórias por tema, com critérios, RF, issue e situação; escritas a partir das issues |
| `endpoints-da-api.md` | Quais rotas a API tem, quem pode chamar cada uma e que RF atendem? | Referência de entrega do TCC; atualizar a tabela do módulo ao criar ou mudar rota |
| `relatorio-de-testes.md` | Quantos testes existem, quanto cobrem e quais regras provam? | Relatório de entrega do TCC; números de 27/10/2026, refazer pela seção 8 quando o código mudar |
| `processo-de-desenvolvimento.md` | Como o sistema foi construído: issues, quadro, branches, PRs, ADRs e orientação? | Base da metodologia do artigo; números de 27/10/2026, refazer pela seção 8 |
| `declaracao-de-uso-de-ia.md` | Onde a IA entrou no trabalho e como o uso foi controlado? | Completo (03/11/2026); conferir se a UFPR exige modelo próprio |
| `como-funciona-o-xp.pdf` | Como o XP é calculado e concedido? | Material de apoio sobre a gamificação |
| `estado-da-implementacao.md` | O que existia no ponto em que o retrato foi produzido? | Snapshot técnico; verificar data/commit antes de assumir atualidade |
| `backlog-retroativo.md` | Como o trabalho realizado e pendente foi reconstruído em issues? | Sequência canônica `JCxxxx` e planejamento |
| `status-semanal.md` | O que foi comunicado à orientação nesta semana, e o que ficou em aberto? | Mensagem viva de status; atualizada a cada reunião |
| `design.md` | Como a interface deve parecer: temas, tokens, componentes? | Contrato visual do frontend; ler antes de criar ou alterar qualquer tela |

## Ordem recomendada para entender o projeto

1. [`../README.md`](../README.md) — visão geral e execução local.
2. `requisitos-originais-v1.1.md` — intenção inicial.
3. `modelagem-inicial.md` — desenho inicial.
4. `prototipos/INVENTARIO.md` — experiência concebida.
5. [`requisitos.md`](requisitos.md) — rastreabilidade próxima do código.
6. [`estado-da-implementacao.md`](estado-da-implementacao.md) — estado implementado registrado.
7. [`decisoes/`](decisoes/) — decisões que explicam a arquitetura atual.
8. `backlog-retroativo.md` — histórico consolidado e trabalho futuro.

## ADRs

Os Architecture Decision Records registram decisões duradouras, alternativas avaliadas e consequências.

| ADR | Tema |
|---|---|
| ADR-001 | Geração/exportação LaTeX do artigo |
| ADR-002 | Integração com RPG Paper Maker (substituído pelo ADR-017) |
| ADR-003 | Armazenamento de arquivos |
| ADR-004 | Delta como formato do texto rico |
| ADR-005 | Gamificação como dona do XP |
| ADR-006 | Turma como dona do vínculo professor-aluno |
| ADR-007 | Monólito modular — registro retroativo em PR documental |
| ADR-017 | Vídeo narrativo no lugar do jogo |

Um ADR retroativo não significa que a decisão foi tomada na data do documento. Significa que uma decisão já refletida no sistema foi formalizada posteriormente para preservar sua justificativa.

## Requisitos e rastreabilidade

A especificação original possui RF01–RF65 e RNF01–RNF16.

Não crie automaticamente uma issue por requisito. Uma fatia funcional pode atender vários RFs ao mesmo tempo, desde que a issue preserve:

- requisitos relacionados;
- critérios de aceitação;
- critérios/cenários de teste;
- dependências;
- referência a protótipo/ADR quando existir.

Quando o código implementar uma capacidade que não constava da especificação original, registre-a como evolução/proposta em vez de reescrever o documento histórico.

## Protótipos

Os protótipos são evidência de intenção de produto e UX. Eles não comprovam que uma tela ou comportamento foi implementado.

Exemplo importante: existem protótipos completos das Fases 3–5 e das missões interativas, mas a existência desses artefatos não transforma essas funcionalidades em concluídas.

## Modelagem inicial

A modelagem inicial mostra uma arquitetura mais simples, com organização clássica `Controller → Service → entidade/repository` e fluxos que posteriormente foram refinados.

Entre as evoluções do sistema estão:

- adoção de monólito modular;
- Facades como fronteiras públicas;
- eventos Spring entre módulos;
- submissões imutáveis/versionadas;
- gamificação desacoplada da avaliação;
- turma como dona do vínculo professor-aluno;
- ausência de foreign keys entre módulos.

## Backlog `JCxxxx`

O backlog usa identificadores estáveis no formato:

```text
JC0001
JC0002
JC0003
```

O `#` do GitHub não deve ser usado como ordem funcional. O título da issue descreve a entrega, e convenções como `feat`, `fix`, `docs` e `chore` ficam apenas em commits/branches.

O documento `backlog-retroativo.md` mantém o índice canônico entre `JCxxxx`, número da issue, situação e entrega.

## Manutenção por agentes

Para alterações assistidas por IA, leia também:

- [`../CLAUDE.md`](../CLAUDE.md)
- `../AGENTS.md`

Esses arquivos definem regras de domínio, fronteiras arquiteturais, estilo de código, testes e convenções de issues/PRs.

## Regra para divergências

Quando duas fontes divergem, não escolha silenciosamente uma delas.

Registre explicitamente se o item representa:

- **planejado**;
- **prototipado/modelado**;
- **decidido**;
- **implementado**;
- **pendente**.

Essa distinção é parte do histórico acadêmico e técnico do projeto.