# Declaração de uso de inteligência artificial — Jornada Científica

> **RASCUNHO.** Os números vêm do histórico do git. Os trechos marcados **[A PREENCHER]**
> só o autor sabe responder. Antes da entrega, confira com a orientação e com o
> regulamento se a UFPR exige modelo próprio para esta declaração.

---

## 1. Texto para a monografia

> Durante o desenvolvimento deste trabalho foi utilizado o assistente de programação
> Claude Code (Anthropic), com os modelos Claude Sonnet 5, Claude Opus 5 e Claude Opus 5.5,
> entre agosto e outubro de 2026. A ferramenta foi empregada na escrita de código, de
> testes automatizados e de documentação técnica, sempre a partir de instruções do autor
> e de regras de projeto registradas no arquivo `CLAUDE.md` do repositório.
>
> Os requisitos, as regras de domínio e as decisões de arquitetura têm origem na
> especificação do projeto e nas reuniões de orientação. As decisões com alternativas
> foram registradas em ADRs aprovados pelo autor. Todo código gerado foi revisado,
> testado e integrado pelo autor por meio de pull requests.
>
> O sistema entregue não usa inteligência artificial: a avaliação das produções dos
> alunos é sempre feita por um professor.
>
> **[A PREENCHER: dizer se a IA foi usada na escrita do texto da monografia e como.]**
>
> O autor assume a responsabilidade integral pelo conteúdo do trabalho.

---

## 2. Evidência no repositório

Cada commit feito com a ferramenta traz a linha `Co-Authored-By: Claude …` no fim da
mensagem.

| Item | Valor |
|---|---|
| Commits de trabalho (sem merge) | 231 |
| Com coautoria da IA | 176 (76%) |
| Por modelo | Sonnet 5: 12 (28/08) · Opus 5: 65 (29/08 a 20/09) · Opus 5.5: 99 (23/09 a 27/10) |
| Por autor | Arthur Toso: 176 de 177 · João Buss: 0 de 54 |

Os commits de João não têm essa linha. Isso **não prova** que ele não usou IA, só que
nenhum commit dele a registra. **[A PREENCHER: confirmar com João Buss.]**

Para refazer a contagem:

```powershell
git log --no-merges --oneline | Measure-Object
git log --grep='Co-Authored-By: Claude' --oneline | Measure-Object
```

---

## 3. Onde a IA entrou

| Atividade | Uso | O que ficou com o autor |
|---|---|---|
| Código do backend e do frontend | Escrita das fatias verticais (migration, entidade, serviço, controller, tela) a partir da issue | Escolher a tarefa, aprovar o plano antes de tabelas e fronteiras novas, revisar o diff, conferir no navegador |
| Testes automatizados | Escrita dos testes de cada fatia, incluindo os das regras de domínio | Definir quais regras precisam de teste (CLAUDE.md §2) |
| Arquitetura | Levantar alternativas e redigir os ADRs | Escolher a alternativa e aprovar o ADR |
| Issues e backlog | Redigir as issues JCxxxx e reconstruir o backlog retroativo | Priorizar e decidir o que entra |
| Documentação de entrega | Redigir os documentos de `docs/`, gerar os diagramas (draw.io) e capturar as telas do manual | Revisar o texto e validar com a orientação |
| Requisitos | Organizar e numerar os pedidos da orientação | Os pedidos vêm dos professores. A IA não cria requisito (CLAUDE.md §8, item 4) |

**[A PREENCHER: outros usos, como estudo de conceitos, preparação da banca ou revisão de
texto.]**

---

## 4. Como o uso foi controlado

O `CLAUDE.md`, na raiz do repositório, é lido pela ferramenta no início de cada sessão. Ele
fixa regras que limitam o que a IA pode fazer sozinha:

- **Regras de domínio invioláveis** (§2): se uma tarefa parecer exigir quebrar uma delas,
  a ferramenta tem de parar e perguntar.
- **Planejar antes de codar** (§8, §11) em toda tarefa que crie tabela, mude fronteira de
  módulo ou introduza um conceito novo de framework. O código só vem depois da aprovação
  do autor.
- **Nenhuma dependência nova sem perguntar** (§8).
- **Modo didático** (§11):
  - código explícito em vez de conciso;
  - comentários sobre o comportamento de framework que não aparece no arquivo;
  - ao fim de cada fatia, um conceito explicado e uma pergunta de verificação ao autor.

  O objetivo é que o autor entenda e consiga defender e manter todo o código.
- **Testes passando** antes de dar a tarefa por concluída (§8).
- **Commits pequenos**, um por fatia, para o diff inteiro poder ser lido (§11).

---

## 5. Limites

- A IA errou em pontos que só a execução real mostrou. Dois desses erros estão nas issues
  JC0125 e JC0126 (`relatorio-de-testes.md`, seção 6). Por isso a conferência manual no
  navegador fez parte do processo.
- Os números de cobertura, as contagens e as tabelas dos documentos foram tirados do
  código e do git por comandos que estão em cada documento, para poderem ser conferidos
  sem depender da ferramenta.
