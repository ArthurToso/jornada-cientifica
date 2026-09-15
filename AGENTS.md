# AGENTS.md — Jornada Científica

Este arquivo orienta agentes de IA e automações que atuem neste repositório. Ele não substitui o `CLAUDE.md`, os ADRs nem os requisitos: funciona como índice operacional para reduzir mudanças inconsistentes.

## 1. Antes de qualquer alteração

Leia, nesta ordem:

1. a issue ou tarefa atual;
2. `CLAUDE.md`;
3. os ADRs relacionados em `docs/decisoes/`;
4. `docs/requisitos.md` e `docs/estado-da-implementacao.md` quando a tarefa envolver requisito, fluxo ou rastreabilidade;
5. o código e os testes do módulo afetado.

Se materiais externos forem fornecidos (requisitos originais, diagramas, protótipos do Figma, atas ou textos acadêmicos), trate-os como fontes históricas ou de especificação e não como prova automática do comportamento atual. Quando houver divergência, registre explicitamente: **planejado**, **decidido**, **implementado** e **pendente**.

## 2. Regras de domínio que não podem ser quebradas

- Submissões são imutáveis. Nova tentativa cria nova versão; nunca sobrescreva o conteúdo anterior.
- Histórico de submissões e feedbacks é permanente.
- Uma etapa aprovada pode receber nova versão e voltar para `EM_ANALISE`; XP já concedido não é removido.
- O "valor do momento" de uma etapa é calculado em um único ponto de domínio: a submissão aprovada mais recente; se não houver aprovada, a mais recente enviada.
- Conteúdo das fases deve ser configurável em banco, não hardcoded.
- Todo endpoint respeita o papel do usuário e o vínculo professor-aluno.
- O sistema não corrige automaticamente conteúdo científico: toda avaliação de submissão é humana.

Se uma tarefa exigir contrariar alguma dessas regras, pare e apresente o conflito antes de alterar código.

## 3. Arquitetura

O backend é um **monólito modular**. Cada pacote de primeiro nível sob `br.ufpr.jornadacientifica` representa um módulo.

Regras obrigatórias:

- um módulo não importa `dominio`, `infra` ou `aplicacao` de outro módulo;
- comunicação síncrona entre módulos passa por uma `Facade` pública e DTOs;
- comunicação assíncrona entre módulos usa eventos Spring;
- evento consumido por outro módulo pertence a `api/evento/`;
- não criar foreign key entre tabelas de módulos diferentes;
- referências entre módulos usam UUIDs opacos e são resolvidas por Facades;
- tabelas usam prefixo do módulo (`idt_`, `jrn_`, `sub_`, `arq_`, `gam_`, `trm_` etc.).

Antes de criar tabela, alterar fronteira de módulo, mudar formato de armazenamento ou adicionar dependência, consulte os ADRs existentes e apresente um plano antes de codificar.

## 4. Backend

Stack atual: Java 21, Spring Boot 3.x, Spring Web, Spring Data JPA, Spring Security/JWT, Bean Validation, PostgreSQL, Flyway e Maven.

Convenções:

- domínio em português; termos de framework podem permanecer em inglês;
- entidades JPA usam UUID como PK gerada pela aplicação;
- não usar `@Data` em entidade;
- evitar setters públicos; mudança de estado deve ocorrer por método de domínio nomeado;
- DTOs preferencialmente como `record`;
- controller nunca expõe entidade JPA;
- datas persistidas em `Instant`/UTC;
- erros HTTP passam pelo handler central e usam `ProblemDetail`;
- nenhuma mudança de schema sem migration Flyway nova;
- nunca editar migration já aplicada;
- `ddl-auto` deve permanecer em `validate`.

## 5. Frontend

O frontend atual usa Angular standalone, signals, Router, Quill/ngx-quill e SCSS/Bootstrap conforme dependências do projeto.

Regras:

- respeitar guards por papel;
- não duplicar regra de domínio no frontend;
- limites e configurações de fase/etapa devem vir do backend quando configuráveis;
- erros de negócio devem ser identificados por código/propriedade estável, não por comparação de texto humano;
- preservar o fluxo de aluno e professor documentado nos requisitos e no estado da implementação.

Protótipos são referência de UX e intenção, não contrato técnico absoluto. Se o protótipo divergir do comportamento já aprovado em ADR ou regra de domínio, registre a divergência antes de mudar o sistema.

## 6. Testes

- regra de negócio em `dominio`: teste unitário puro, sem subir Spring;
- controller: `@WebMvcTest` com dependências mockadas;
- service/caso de uso: cobrir regras de autorização, estado e bordas relevantes;
- toda regra de domínio inviolável precisa de teste explícito;
- ao corrigir bug, adicione teste que falhe antes da correção sempre que viável;
- rode a suíte afetada antes de concluir a tarefa.

Comandos usuais:

```bash
cd backend && ./mvnw test
cd backend && ./mvnw verify
cd frontend && npm test
cd frontend && npm run build
```

## 7. Estilo de implementação

O projeto é didático e será defendido academicamente. Prefira código explícito e fácil de explicar.

- não usar `var`;
- evitar streams longos ou encadeamentos densos;
- evitar ternários aninhados;
- não criar abstração para um único caso sem necessidade concreta;
- não adicionar biblioteca sem justificar e obter aprovação;
- comentar comportamento invisível de framework, decisões não óbvias e armadilhas reais — não repetir o que o código já diz.

## 8. Documentação e rastreabilidade

Ao implementar ou documentar uma capacidade:

- relacione os RF/RNF existentes quando houver correspondência sustentada pela fonte;
- não invente código de requisito para preencher lacuna;
- em controller que atende requisito documentado, mantenha o código RF no Javadoc;
- decisões arquiteturais duradouras devem ser avaliadas para ADR;
- ADR retroativo deve deixar claro que documenta uma decisão já adotada no código;
- quando houver diferença entre requisito original e implementação atual, registre a diferença em vez de "corrigir" silenciosamente o histórico.

Para backlog retroativo, classifique cada item como uma destas situações:

- `CONCLUIDO` — há evidência no código/commit;
- `PARCIAL` — parte da capacidade existe;
- `PENDENTE` — requisito/protótipo existe, mas não há implementação suficiente;
- `DOCUMENTACAO` — trabalho histórico de requisito, modelagem, ADR ou prototipação;
- `DECISAO` — decisão arquitetural ou de modelagem.

## 9. Issues

### 9.1 Identificador e título

Toda issue do backlog da Jornada Científica deve possuir um identificador estável e sequencial no formato:

```text
JC0001 — Nome da funcionalidade ou entrega
JC0002 — Próxima funcionalidade ou entrega
```

Regras:

- usar exatamente `JC` + quatro dígitos, sem hífen entre `JC` e o número;
- o identificador `JCxxxx` é independente do número `#` interno do GitHub;
- a sequência representa a ordem histórica/lógica do backlog e não precisa coincidir com a ordem em que as issues foram criadas no GitHub;
- nunca reutilizar um identificador já atribuído;
- o título deve descrever **a funcionalidade, capacidade, decisão ou entrega que será compreendida pelo leitor do backlog**;
- não usar no título de issue convenções de commit como `feat(...)`, `fix(...)`, `docs:`, `chore:` ou `refactor:`;
- detalhes de implementação, módulo e commits de evidência pertencem ao corpo da issue.

Exemplos preferidos:

```text
JC0012 — Submissões versionadas e histórico de produções
JC0026 — XP, níveis, emblemas e conquistas do aluno
JC0048 — Comunicação segura via HTTPS no ambiente implantado
```

Evite:

```text
JC0012 — feat(submissao): implementar submissões
JC0026 — feat(gamificacao): adicionar XP
```

### 9.2 Conteúdo

Histórias funcionais devem, quando fizer sentido, usar:

> **Como** [ator]\
> **Quero** [capacidade]\
> **Para** [objetivo]

E conter:

- contexto;
- requisitos relacionados;
- escopo e fora de escopo;
- critérios de aceitação verificáveis;
- critérios/cenários de teste;
- dependências;
- referências a protótipo, ADR, código ou documento;
- situação histórica (`CONCLUIDO`, `PARCIAL`, `PENDENTE`, `DOCUMENTACAO` ou `DECISAO`).

Tarefas técnicas, modelagens e ADRs não precisam ser forçadas ao formato Como/Quero/Para; use objetivo, contexto, entregáveis e critérios de validação.

Quando uma iniciativa for ampla (por exemplo Biblioteca, Comunidade ou Artigo Final), mantenha uma issue de visão macro e decomponha a implementação em issues menores, rastreáveis e testáveis.

## 10. Branches, commits e PRs

Prefira uma mudança coerente por branch/PR.

Padrões sugeridos:

- `docs/...` para documentação e ADRs;
- `feat/<modulo>-...` para capacidade funcional;
- `fix/<modulo>-...` para correção;
- `test/<modulo>-...` para reforço de testes;
- `refactor/<modulo>-...` para refatoração sem mudança funcional.

Commits em português e com escopo quando aplicável, por exemplo:

```text
feat(submissao): registra nova versao da producao
docs(arquitetura): registra monolito modular em ADR
test(jornada): cobre reabertura de etapa aprovada
```

As convenções de commit acima são válidas para **commits e branches**, não para títulos de issue.

Evite PRs que misturem documentação histórica, refatoração e feature nova sem necessidade.

## 11. Ao concluir uma tarefa

Informe de forma curta:

1. o que mudou;
2. quais testes foram executados;
3. qual decisão ou conceito o mantenedor precisa entender;
4. qual é o próximo passo natural.

Nunca declare uma tarefa como concluída se a suíte relevante não foi executada ou se restar conflito conhecido com requisito/ADR.
