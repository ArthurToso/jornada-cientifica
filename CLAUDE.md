# CLAUDE.md — Jornada Científica

Contexto permanente do projeto. Leia este arquivo inteiro antes de qualquer tarefa.

---

## 1. O que é o projeto

Plataforma web gamificada para ensinar escrita de artigos científicos a estudantes de
graduação. TCC do curso TADS/UFPR.

O aluno percorre 5 fases. Cada fase combina:
1. Uma **orientação do professor** (texto + anexo opcional)
2. Uma **missão**: o trecho da fase no vídeo narrativo da jornada (opcional, ADR-017)
3. Uma ou mais **tarefas de escrita** submetidas para avaliação humana
4. **Feedback do professor**, com aprovação ou pedido de revisão
5. **Recompensas** (XP, emblemas, nível)

> **Ponto central de modelagem:** a plataforma NÃO é um jogo que se autoavalia. É um
> fluxo de trabalho assíncrono entre aluno e professor, com uma camada de gamificação
> por cima. Toda submissão é avaliada por uma pessoa. Nunca implemente correção
> automática de conteúdo científico.

### Fases

| # | Nome | Produção do aluno |
|---|------|-------------------|
| 1 | Aprendiz de Título | Título do artigo |
| 2 | Especialista em Introdução e Fundamentação Teórica | 3 a 5 PDFs de artigos relacionados, Introdução, Fundamentação |
| 3 | Arquiteto de Metodologia | Seção de Metodologia |
| 4 | Mestre de Resultados | Seção de Resultados |
| 5 | Boss Fight: O Criador de Artigos | Resumo, Conclusão e edição final do artigo completo, exportado em LaTeX |

---

## 2. Regras de domínio invioláveis

Estas regras vieram de orientação acadêmica e não são negociáveis. Se uma tarefa parecer
exigir violar uma delas, **pare e pergunte**.

1. **Submissão é imutável.** Nunca faça `UPDATE` no conteúdo de uma submissão existente.
   Nova tentativa = nova linha, com `numeroVersao` incrementado.
2. **Histórico é permanente.** Submissões e feedbacks nunca são deletados nem
   sobrescritos. O aluno precisa ver toda a evolução do trabalho dele.
3. **Aprovação é reversível pelo próprio aluno.** Um item aprovado pode ser alterado.
   Ao submeter nova versão de um item aprovado, a etapa volta para `EM_ANALISE` e
   precisa de nova aprovação do professor. XP já concedido **não** é removido.
4. **"Valor do momento"** de uma etapa = conteúdo da submissão mais recente **aprovada**;
   se não houver nenhuma aprovada, o da mais recente enviada. Esse cálculo mora em um
   único método de domínio — não replique essa lógica em controller nem no frontend.
5. **Conteúdo das fases é configurável em banco**, nunca hardcoded (RNF14).
6. **Todo endpoint verifica o papel do usuário.** Aluno só enxerga a própria jornada.
   Professor só avalia alunos das turmas dele.

---

## 3. Stack

### Backend
- Java 21, Spring Boot 3.x
- Spring Web, Spring Data JPA, Spring Security (JWT), Bean Validation
- PostgreSQL 16
- Flyway para migrations
- Maven
- JUnit 5 + AssertJ + MockMvc

### Frontend
<!-- ═══ BLOCO ESPECÍFICO DE FRAMEWORK — trocar aqui se mudar para Vue ═══ -->
- Angular 17+ (standalone components, signals)
- Angular Router com guards por papel
- Quill (editor de texto rico) — via `ngx-quill`
- SCSS, sem framework de UI pesado
- Build: `ng build` / dev: `ng serve`
<!-- ═══ FIM DO BLOCO ═══ -->

### Outros
- Vídeo narrativo em pixel art (`video-tcc/`), um trecho por fase em
  `frontend/public/videos/` (ADR-017)
- Docker Compose para o Postgres local

---

## 4. Estrutura do repositório

```
/
├── CLAUDE.md
├── docker-compose.yml
├── backend/
│   ├── pom.xml
│   └── src/main/java/br/ufpr/jornadacientifica/
│       ├── JornadaCientificaApplication.java
│       ├── comum/              # exceções, respostas de erro, utilitários
│       ├── identidade/         # usuário, autenticação, papéis
│       ├── turma/              # turma, matrícula, vínculo professor-aluno
│       ├── jornada/            # progressão do aluno, fases, desbloqueio
│       ├── submissao/          # submissões, versões, feedbacks, estados
│       ├── arquivo/            # upload/armazenamento de PDFs e anexos
│       ├── gamificacao/        # XP, níveis, emblemas
│       ├── notificacao/        # central de notificações (sino), só escuta eventos
│       ├── artigo/             # montagem e exportação LaTeX
│       ├── biblioteca/         # materiais de apoio
│       └── comunidade/         # fórum
├── frontend/
└── docs/
    ├── prototipos/             # PNGs exportados do Figma
    │   └── README.md           # mapa tela → RF → arquivo
    ├── requisitos.md           # RF01–RF65 + novos
    ├── design.md               # contrato visual: temas, tokens, componentes
    └── decisoes/               # ADRs numerados
```

---

## 5. Arquitetura: monólito modular

Cada pasta sob `br.ufpr.jornadacientifica.` é um **módulo**. Estrutura interna:

```
submissao/
├── api/            # controllers REST + DTOs de entrada/saída
│   └── evento/     # eventos de dominio que OUTRO módulo escuta (contrato público)
├── dominio/        # entidades JPA, enums, regras de negócio, eventos internos
├── aplicacao/      # services (casos de uso, @Transactional)
├── infra/          # repositories Spring Data
└── SubmissaoFacade.java   # ÚNICO ponto de entrada para outros módulos
```

### Fronteiras — regras rígidas

- Um módulo **nunca** importa `dominio`, `infra` ou `aplicacao` de outro módulo.
- Comunicação síncrona entre módulos passa **exclusivamente** pela `Facade` pública,
  trocando DTOs — nunca entidades JPA.
- Comunicação assíncrona usa eventos de domínio Spring
  (`ApplicationEventPublisher` + `@TransactionalEventListener`).
  Exemplo: `submissao` publica `SubmissaoAprovadaEvent`; `gamificacao` escuta e concede XP.
  `submissao` não conhece `gamificacao`.
- **Evento que outro módulo vai escutar mora em `api/evento/`, nunca em `dominio/`.**
  A classe do evento é um contrato público (mesmo raciocínio de DTO) — se morasse em
  `dominio/evento/`, o módulo que escuta precisaria importar `dominio` de outro módulo,
  violando a regra acima. Evento que só o próprio módulo publica e escuta (nenhum outro
  módulo depende dele) pode ficar em `dominio/evento/`.
- **Sem foreign key entre tabelas de módulos diferentes.** Guarde o UUID e resolva via Facade.
- Cada módulo prefixa suas tabelas: `sub_submissao`, `gam_emblema`, `idt_usuario`.

Essa separação é o argumento de "monólito modular" que vai ser defendido na banca.
Violá-la esvazia a justificativa arquitetural do trabalho.

---

## 6. Convenções de código

- **Domínio em português** (`Submissao`, `Feedback`, `Jornada`, `avaliarSubmissao`).
  Termos técnicos de framework ficam em inglês (`Repository`, `Controller`, `Service`).
- Entidades JPA: PK `UUID`, gerada na aplicação. Sem `@Data` do Lombok em entidade —
  use `@Getter` e construtores explícitos.
- Setters públicos em entidade são proibidos. Mudança de estado acontece por método
  de domínio nomeado (`aprovar()`, `solicitarRevisao(String)`).
- DTOs são `record`. Nunca exponha entidade JPA em controller.
- Datas: `Instant` no banco (UTC), conversão para fuso local só na apresentação.
- Erros: `@RestControllerAdvice` central em `comum`, retornando RFC 7807 (`ProblemDetail`).

### Migrations
- **Toda mudança de schema é uma migration Flyway nova.** Nunca edite uma migration já
  aplicada. Nunca use `ddl-auto: update` — a configuração é `validate`.
- Nome: `V{n}__{descricao_snake_case}.sql` em `src/main/resources/db/migration`.

### Rastreabilidade acadêmica
Todo método de controller que atende um requisito documentado leva o código no Javadoc:

```java
/** Submete a produção escrita do aluno para avaliação. RF24, RF25. */
```

Isso alimenta a seção de resultados do artigo. Não pule.

### Testes
- Regra de negócio em `dominio` → teste unitário puro, sem Spring.
- Endpoint → `@WebMvcTest` com service mockado.
- Toda regra da seção 2 deste arquivo precisa de teste explícito.

---

## 7. Comandos

```bash
# Banco
docker compose up -d

# Backend
cd backend && ./mvnw spring-boot:run
cd backend && ./mvnw test
cd backend && ./mvnw verify

# Frontend
cd frontend && npm install
cd frontend && ng serve
cd frontend && ng test
```

Backend em `http://localhost:8080`, frontend em `http://localhost:4200`.

---

## 8. Como trabalhar comigo

1. **Uma fatia vertical por vez.** Migration → entidade → service → controller → teste →
   tela. Não gere seis módulos de uma vez.
2. **Planeje antes de codar** em qualquer tarefa que crie tabela ou mude fronteira de
   módulo. Apresente o plano e espere aprovação.
3. **Não adicione dependência sem perguntar.** Justifique o porquê.
4. **Não invente requisito.** Se o pedido não cobre um caso, pergunte em vez de decidir
   sozinho e seguir.
5. **Não crie arquivo de documentação** (`README`, `RESUMO.md`, etc.) a menos que eu peça.
6. **Rode os testes** antes de dizer que terminou.
7. Ao terminar uma fatia, liste em duas linhas o que mudou e qual o próximo passo natural.
8. Commits: `feat(submissao): registra versão de submissão`. Mensagem em português.
9. **Antes de propor mudança de formato de armazenamento, de biblioteca de conversão, ou
   de fronteira entre módulos, verifique se já existe ADR sobre o assunto** (seção 12,
   `docs/decisoes/`) e cite-o. Se a proposta contraria um ADR aceito, diga isso
   explicitamente e apresente o motivo — não reabra a decisão em silêncio.
10. **Antes de criar ou alterar qualquer tela, leia `docs/design.md`** e siga os tokens e
    componentes dele. Nenhuma cor hexadecimal fora de `_tokens.scss`. Mudou uma cor ou um
    componente? Atualize o `design.md` no mesmo commit (seção 12 dele).

---

## 9. Glossário

| Termo | Significado no código |
|---|---|
| **Jornada** | Instância de progresso de um aluno na plataforma. Um aluno, uma jornada. |
| **Fase** | Uma das 5 etapas macro. Configurável em banco. |
| **Etapa** | Unidade avaliável dentro de uma fase (ex.: "Título", "Introdução"). Uma fase tem N etapas. |
| **Orientação** | Texto + anexo que o professor publica no início de uma fase. |
| **Submissão** | Registro imutável e versionado de uma produção escrita do aluno para uma etapa. |
| **Feedback** | Avaliação do professor sobre uma submissão específica. |
| **Missão** | Trecho do vídeo narrativo que abre a fase (`missao-fase-{ordem}.mp4`). Opcional. |
| **Recompensa** | XP, emblema ou nível concedido ao concluir etapa/fase. |

---

## 10. Estados de uma etapa

```
NAO_INICIADA            (não é gravado: é a ausência de linha em jrn_progresso_etapa)
   ↓ (aluno envia a 1ª versão)
EM_ANALISE ◄─────────────┐  (reenviar em EM_ANALISE continua em EM_ANALISE)
   ↓ (professor avalia)   │
   ├─ APROVADA            │
   │     ↓ (aluno envia nova versão)
   │     └────────────────┤
   └─ REVISAO_NECESSARIA  │
         ↓ (aluno envia nova versão)
         └────────────────┘
```

A transição `APROVADA → EM_ANALISE` é a regra que a professora pediu explicitamente e é
a que mais gente esquece. Ela precisa ter teste.

`EM_ANDAMENTO` existe no enum `EstadoProgressoEtapa` e no `CHECK` da V3, mas nenhum
método o atribui: o primeiro envio leva direto de `NAO_INICIADA` a `EM_ANALISE`
(`ProgressoEtapa.registrarEnvio`). Diagrama UML em `docs/diagramas/diagrama-de-estados.drawio`.

## 11. Modo didático

Este projeto é um TCC. Vou defender este código em banca e mantê-lo sozinho depois.
Código que eu não entendo não serve, mesmo que funcione.

### Escreva explícito, não elegante
- Prefira código verboso e óbvio a código conciso e esperto.
- Sem `var` — declare o tipo.
- Nada de stream encadeado com mais de dois passos. Se ficar denso, use `for`.
- Sem ternário aninhado. Sem operador condicional dentro de expressão maior.
- Um método faz uma coisa e o nome diz qual. Método a mais é melhor que linha densa.
- Não crie abstração "para facilitar depois": interface com uma implementação só,
  generics sem necessidade, camada de mapper genérica. Só abstraia o que já tem
  dois casos concretos.
- Não use recurso de linguagem ou de framework que não seja o caminho padrão da
  documentação oficial, sem antes me explicar por quê.

### Explique antes de escrever
Em qualquer tarefa que crie tabela, mude fronteira de módulo, ou introduza um conceito
novo de framework: apresente antes, em português, o que vai fazer, qual alternativa
descartou e por quê. Espere minha resposta.

### Comente o que é invisível
Não comente o que o código já diz. Comente:
- Comportamento de framework que não é visível no arquivo (proxy de @Transactional,
  ordem de filtro, quando um listener de evento roda, ciclo de vida de componente)
- Por que uma decisão foi tomada, quando havia alternativa razoável
- Armadilhas conhecidas (lazy loading, condição de corrida, ordem de migration)

### Ao terminar uma fatia
Feche com:
1. Duas linhas sobre o que mudou
2. **Um conceito que eu preciso entender** para manter esse trecho, em 3 a 5 linhas,
   em português, sem jargão desnecessário
3. Uma pergunta de verificação sobre esse conceito, para eu responder

### Commits
Um commit por fatia vertical, pequeno o suficiente para eu ler o diff inteiro.
Nunca um commit gigante no fim da sessão.

---

## 12. Decisões registradas

Os ADRs em `docs/decisoes/` fixam decisões já tomadas. Leia o ADR antes de propor
alternativa em qualquer um destes assuntos.

| ADR | Assunto | Status | Alternativa descartada |
|---|---|---|---|
| [001](docs/decisoes/ADR-001-geracao-latex.md) | Geração do artigo final em LaTeX (Fase 5): conversor manual Delta → LaTeX, `.zip` em LaTeX comum para o Overleaf | aceito em parte (template SBC descartado em 03/11/2026) | Pandoc como processo externo e biblioteca Java de conversão — nenhuma lê Delta; e compilar o PDF no servidor, em vez de entregar o `.zip` para o Overleaf |
| [002](docs/decisoes/ADR-002-integracao-rpg-paper-maker.md) | RPG Paper Maker embutido em `<iframe>`, comunicação por `postMessage` | substituído pelo ADR-017 (23/11/2026) | Trocar o motor de jogo; embutir o jogo na mesma origem sem iframe; `sandbox="allow-scripts"` sem `allow-same-origin` |
| [003](docs/decisoes/ADR-003-armazenamento-de-arquivos.md) | PDFs e anexos no filesystem local, banco guarda só o caminho | aceito, com obrigação de backup duplo | Guardar os bytes em `bytea` no Postgres |
| [004](docs/decisoes/ADR-004-delta-como-formato-do-texto-rico.md) | Delta do Quill como formato único do `TEXTO_RICO` | aceito | Guardar HTML (ou Delta e HTML em paralelo, sem regra de qual manda) |
| [005](docs/decisoes/ADR-005-gamificacao-como-dona-do-xp.md) | `gamificacao` é dona do XP e reage a eventos; nenhum módulo a importa | aceito | Manter `jrn_jornada.xp_total` em paralelo; e confiar na idempotência de quem publica o evento, em vez de guardar o livro-razão do lado de quem concede |
| [006](docs/decisoes/ADR-006-turma-como-dona-do-vinculo.md) | `turma` é dona do vínculo professor-aluno; a `TurmaFacade` só responde vínculo (sim/não ou ids, nunca DTO de turma) e o módulo não importa nenhum outro | aceito | Aluno em N turmas ao mesmo tempo; e jornada livre para aluno sem turma, sem avaliador |
| [007](docs/decisoes/ADR-007-monolito-modular.md) | Backend como monólito modular: módulos por pacote, Facade pública, eventos em `api/evento/`, sem FK entre módulos | aceito (registro retroativo) | Monólito em camadas sem fronteiras de módulo; microsserviços; e Maven multi-module (não adotado por ora) |
| [008](docs/decisoes/ADR-008-identidade-visual.md) | Identidade visual: tema espacial em modo escuro (padrão) e claro, cor por função, folha clara só no texto longo | aceito | Direções A (Céu aberto), B (Espaço profundo) e C (Mapa da expedição, cujo mapa foi aproveitado); e só modo escuro |
| [009](docs/decisoes/ADR-009-beneficios-na-gamificacao.md) | Benefícios como recompensa da `gamificacao` (`gam_beneficio`), do professor e por fase; anexo com origem `ANEXO_BENEFICIO`; dependências novas `gamificacao → arquivo`, `→ turma` e `→ identidade` | aceito | Módulo próprio `beneficio`; benefício por turma; reusar `ANEXO_ORIENTACAO` |
| [010](docs/decisoes/ADR-010-central-de-notificacoes.md) | Central de notificações: módulo `notificacao` que só escuta eventos, texto gravado na criação, consulta a cada 60 s, só dentro do sistema | aceito | WebSocket/SSE; e-mail; cada módulo guardar as próprias notificações; montar o texto na leitura |
| [013](docs/decisoes/ADR-013-foto-de-perfil-no-modulo-arquivo.md) | Foto de perfil: o módulo `arquivo` recebe a imagem e avisa a `identidade` (dependência nova `arquivo → identidade`); a `identidade` guarda só o id e não depende de ninguém | aceito | `identidade` chamar a `ArquivoFacade` (fecharia o ciclo identidade → arquivo → turma → identidade), com ou sem `@Lazy`; guardar a imagem na `identidade` |
| [014](docs/decisoes/ADR-014-artigo-final-como-documento-proprio.md) | Artigo final como documento próprio: formato `ARTIGO_FINAL` com uma seção por etapa de origem, limite da origem, exportação lê o valor do momento da edição final | aceito | Ajuste voltar para a etapa de origem; tabela de seções própria; um Delta único para o artigo inteiro |
| [015](docs/decisoes/ADR-015-criterio-de-xp.md) | Critério do XP: etapa = 20 + esforço mínimo, bônus da fase = 50 × número, limiar do nível = XP acumulado ao fim da fase | aceito | XP igual para todas as etapas; XP só pelo tipo de produção; sexto nível; calcular o XP em código |
| [016](docs/decisoes/ADR-016-frase-da-jornada-na-gamificacao.md) | Frase da jornada: um trecho por fase em `gam_trecho_da_frase`; "ganhou o trecho" = já tem o crédito de XP da fase; aluno vê sempre o texto atual | aceito | Tabela de concessão por aluno com cópia do texto; trecho na `jrn_fase`; trecho por professor |
| [017](docs/decisoes/ADR-017-video-narrativo-substitui-o-jogo.md) | Vídeo narrativo no lugar do jogo: um trecho por fase, estático (`frontend/public/videos/missao-fase-{ordem}`), opcional, com legenda; exceção registrada ao RNF14 | aceito (substitui o ADR-002) | Vídeo inteiro numa tela só; vídeo por fase no banco; epílogo em tela própria; exigir assistir |
