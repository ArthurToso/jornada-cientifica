# Processo de desenvolvimento — Jornada Científica

**Levantado em:** 27/10/2026, a partir do histórico do git, do GitHub (issues, PRs e quadro)
e dos documentos em `docs/`.

Este documento descreve como o sistema foi construído: quem fez o quê, como o trabalho era
escolhido, registrado, revisado e entregue, e como os pedidos da orientação entraram no
código. Ele é a base da seção de metodologia do artigo.

---

## 1. Resumo em números

| Item | Valor |
|---|---|
| Período | 28/08/2026 (primeiro commit) a 27/10/2026 |
| Pessoas | 2 desenvolvedores (Arthur Toso e João Buss) |
| Commits | 304, sendo 231 de trabalho e 73 de merge |
| Pull requests | 94 (93 integrados, 1 aberto) |
| Issues no GitHub | 126 (112 fechadas, 14 abertas) |
| Decisões registradas (ADRs) | 14 |
| Requisitos vindos da orientação | 14 (RF75 a RF88) |
| Testes automatizados | 928 (621 no backend, 307 no frontend) |

Commits por mês: 32 em agosto, 215 em setembro, 57 em outubro.

---

## 2. Divisão do trabalho

| Pessoa | Commits de trabalho | Onde trabalhou |
|---|---|---|
| Arthur Toso | 177 | Todos os módulos do backend, o frontend, a infraestrutura e a documentação |
| João Buss | 54 | Módulo `artigo` (pré-visualização em folha A4, paginação, citações numéricas e referências) e módulo `biblioteca` (JC0052 a JC0057 e a tela) |

A contagem vem do campo de autor de cada commit sem merge. O módulo sai do escopo do
commit (`feat(artigo)`, `fix(frontend)`…) ou, quando o commit não tem escopo, da issue no
título do PR.

---

## 3. Linha do tempo

| Período | O que aconteceu |
|---|---|
| 28/08 a 14/09 | Esqueleto do projeto e primeiras fatias (login, catálogo de fases, jornada, submissão, avaliação, XP). Ainda sem issues. Os ADRs 001 a 006 registram as decisões de base (LaTeX, RPG Paper Maker, arquivos, Delta, XP, turma) |
| 15/09 | **Backlog retroativo.** O trabalho feito até ali e o que faltava foram reconstruídos em 76 issues, de JC0001 a JC0076 (`backlog-retroativo.md`). O ADR-007 registra, também de forma retroativa, a escolha do monólito modular |
| 20/09 e 21/09 | Primeira mensagem de status para a orientação (`status-semanal.md`) e reunião de orientação. Dela saíram RF75 a RF86: matrícula por lista, benefícios, notificações, WhatsApp do professor, Resumo e Conclusão na Fase 5 e edição final do artigo |
| 23/09 a 24/10 | Desenvolvimento guiado pelas issues, a partir de JC0077. ADRs 008 a 014 (identidade visual, benefícios, notificações, preview, citações, foto de perfil, artigo final). Em 23/10, 21 propostas de gamificação foram discutidas e fechadas como `wontfix` |
| 24/10 a 27/10 | Documentação de entrega: modelo de dados, diagramas, requisitos, manuais, testes, endpoints e histórias de usuário |

---

## 4. Ciclo de uma tarefa

```
issue JCxxxx ──► quadro (Backlog → Ready → In progress → In review → Done)
     │
     ▼
branch feat/…, fix/…, docs/…  ──►  fatia vertical  ──►  testes  ──►  pull request  ──►  merge na main
```

### 4.1 Issue

Toda tarefa nasce como uma issue com identificador estável `JCxxxx`. O número do GitHub
(`#219`) não indica ordem. Há três modelos em `.github/ISSUE_TEMPLATE/`:

| Modelo | Para quê |
|---|---|
| `funcional.yml` | Nova capacidade ligada a um fluxo de usuário |
| `tecnica.yml` | Mudança interna: arquitetura, refatoração, infraestrutura |
| `documentacao.yml` | Documento, diagrama, ADR |

A issue funcional tem situação atual, história (Como / Quero / Para), critérios de
aceitação, critérios de teste e dependências. As histórias de `historias-de-usuario.md`
foram tiradas desse texto.

Rótulos usados: `enhancement` (22), `wontfix` (21), `bug` (4) e `question` (1).

### 4.2 Quadro

O quadro do GitHub Projects tem cinco colunas: **Backlog**, **Ready**, **In progress**,
**In review** e **Done**. Issue nova entra sozinha em Backlog.

### 4.3 Branch e fatia vertical

Cada issue vira uma branch com prefixo do tipo de trabalho. Nos 94 PRs:

| Prefixo | PRs |
|---|---|
| `feat/` | 52 |
| `fix/` | 17 |
| `docs/` | 16 |
| `style/` | 3 |
| `chore/` | 2 |
| outros | 4 |

O trabalho segue a ordem de uma **fatia vertical**: migration → entidade → service →
controller → teste → tela. Uma fatia por vez, um commit por fatia, pequeno o bastante para
ler o diff inteiro (CLAUDE.md §8 e §11).

As mensagens de commit seguem o padrão `tipo(módulo): descrição`, em português. Entre os
231 commits de trabalho: `feat` 109, `docs` 58, `fix` 25, `chore` 13, `style` 11,
`refactor` 5, `test` 3.

### 4.4 Testes antes do PR

A tarefa só é dada por terminada com os testes passando (`./mvnw test` e `ng test`). Cada
camada tem seu tipo de teste:

- regra de domínio: teste unitário puro, sem Spring;
- endpoint: `@WebMvcTest`, com o serviço simulado;
- tela: spec do Jasmine.

Toda regra da seção 2 do CLAUDE.md tem teste nomeado. O mapa está em
`relatorio-de-testes.md`.

Depois dos testes, o fluxo era conferido no navegador seguindo um roteiro. Os dois erros
achados assim (issues JC0125 e JC0126) estão no relatório de testes, seção 6.

### 4.5 Pull request e merge

Todo código chega à `main` por pull request. Depois do primeiro PR (31/08), todo commit
da `main` veio de um PR. Houve duas formas de integração:

- **commit de merge** (69 na `main`), que preserva os commits da branch;
- **squash** (22 na `main`, os do artigo e da biblioteca), que junta a branch num commit só.

A branch é apagada no merge.

---

## 5. Como as decisões foram registradas

### 5.1 ADRs

Uma decisão que tinha alternativa razoável virou um ADR em `docs/decisoes/`, com
contexto, alternativas descartadas e consequências. Antes de propor mudança num desses
assuntos, o ADR é lido e citado (CLAUDE.md §8, item 9).

| ADR | Data | Assunto |
|---|---|---|
| 001 | 04/09 | Geração do artigo final em LaTeX (padrão SBC) |
| 002 | 02/09 | RPG Paper Maker em `<iframe>` com `postMessage` |
| 003 | 04/09 | Arquivos no disco, banco guarda o caminho |
| 004 | 04/09 | Delta do Quill como formato do texto rico |
| 005 | 04/09 | Gamificação como dona do XP |
| 006 | 10/09 | Turma como dona do vínculo professor-aluno |
| 007 | 15/09 | Monólito modular (registro retroativo) |
| 008 | 24/09 | Identidade visual |
| 009 | 28/09 | Benefícios na gamificação |
| 010 | 25/09 | Central de notificações |
| 011 | 29/09 | Preview interno e exportação autossuficiente |
| 012 | 29/09 | Citações numéricas do artigo |
| 013 | 14/10 | Foto de perfil no módulo `arquivo` |
| 014 | 24/10 | Artigo final como documento próprio |
| 017 | 23/11 | Vídeo narrativo no lugar do jogo (substitui o 002) |

### 5.2 CLAUDE.md como contrato

O arquivo `CLAUDE.md`, na raiz, reúne o que não muda de uma tarefa para outra:

- as regras de domínio vindas da orientação;
- as fronteiras entre módulos;
- as convenções de código e o modo de trabalho.

Ele vale para quem desenvolve e para o assistente de IA (ver
`declaracao-de-uso-de-ia.md`). Quando uma regra mudou, por exemplo o estado
`EM_ANDAMENTO`, o arquivo foi atualizado no mesmo commit.

---

## 6. Relação com a orientação

1. **Antes da reunião:** uma mensagem de status vai ao grupo, com o que já funciona e as
   dúvidas abertas. O texto fica em `status-semanal.md` e é reescrito a cada semana.
2. **Na reunião:** os professores pedem mudanças ou respondem as dúvidas.
3. **Depois:**
   - pedido novo vira requisito na Parte 4 de `requisitos.md`, com a data da reunião e a
     issue que o implementa;
   - dúvida respondida vira decisão na tabela do status semanal, e um ADR quando mexe na
     arquitetura.

Os nomes oficiais das fases e das etapas vêm do material dos professores. O código não
troca nomenclatura sem essa confirmação.

Ainda dependem da orientação:

- RF69 a RF74, marcados "a confirmar";
- o critério de XP (JC0090, PR #218 aberto);
- as dúvidas sobre o artigo final (JC0093);
- a missão do RPG na entrega (resolvida em 23/11/2026: virou o vídeo narrativo, ADR-017).

---

## 7. Documentação reconstruída depois

Parte da documentação foi escrita depois do código. Cada documento diz isso na
introdução:

- o backlog retroativo (15/09);
- o ADR-007;
- as histórias de usuário das primeiras issues;
- os diagramas de entrega (24/10 a 27/10), gerados a partir do schema e do código atuais.

Para não confundir o que foi planejado com o que foi feito, os documentos classificam cada
item como **planejado**, **decidido**, **implementado** ou **pendente** (`docs/README.md`,
"Regra para divergências").

---

## 8. Como refazer os números

```powershell
git log --no-merges --oneline | Measure-Object            # commits de trabalho
git log --merges --oneline | Measure-Object               # merges
git log --no-merges --format='%an' | Group-Object         # por autor
gh pr list --state all --limit 300 --json state           # PRs
gh issue list --state all --limit 400 --json state,labels # issues e rótulos
```
