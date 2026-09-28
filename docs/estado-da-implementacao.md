# Estado da implementação — Jornada Científica

Levantamento do que já existe no repositório, gerado a partir do código em
`backend/`, `frontend/` e `docs/`. É um retrato do momento, não um plano.

- **Referência:** commit `0270301` na `main` (merge da gamificação)
- **Data do levantamento:** 08/09/2026

---

## 1. Resumo em uma tela

| Módulo | Backend | Frontend | Situação |
|---|---|---|---|
| `identidade` | ✅ | ✅ | Login, cadastro público de aluno, JWT, papéis |
| `jornada` | ✅ | ✅ | Trilha, fases, etapas, orientação, estados |
| `submissao` | ✅ | ✅ | Submissão versionada, feedback, histórico, avaliação |
| `arquivo` | ✅ | ✅ | Upload/download em filesystem, com origem |
| `gamificacao` | ✅ | ✅ | XP, níveis, emblemas, notificação de nível |
| `comum` | ✅ | — | Exceções, `ProblemDetail`, CORS |
| `turma` | ✅ | ✅ | Turma, matrícula com estado, vínculo professor-aluno |
| `artigo` | ⛔ | ⛔ | Só `package-info.java` — LaTeX investigado no ADR-001 |
| `biblioteca` | ⛔ | ⛔ | Só `package-info.java` |
| `comunidade` | ⛔ | ⛔ | Só `package-info.java` |

Cobertura das fases: **Fase 1 completa ponta a ponta** e **Fase 2 completa ponta a
ponta** (arquivos de referência + Introdução + Fundamentação). As fases 3, 4 e 5
existem no catálogo e aparecem na trilha, mas **sem etapas cadastradas**.

---

## 2. Backend

### 2.1 `identidade` — autenticação e papéis

- `Usuario` (JPA, PK UUID gerada na aplicação) e enum `Papel` (`ALUNO`, `PROFESSOR`).
- Senha em BCrypt. A autenticação é feita à mão em `AuthService` — o
  `UserDetailsServiceAutoConfiguration` está explicitamente excluído no
  `application.yml` para o Boot não criar um usuário padrão a cada start.
- `JwtService` emite e valida o token; `JwtAuthenticationFilter` popula o
  `SecurityContext` com um `UsuarioAutenticado`.
- `SecurityConfig`: stateless, CSRF desligado, só `/api/auth/login` e
  `/api/auth/cadastro` públicos; todo o resto exige autenticação.
- Seeds: `SeedUsuariosLocal` (perfil `local`) e `SeedDemoUsuarios` (perfil `demo`).

**Endpoints**

| Método | Rota | Papel |
|---|---|---|
| POST | `/api/auth/login` | público |
| POST | `/api/auth/cadastro` | público |
| GET | `/api/usuarios/eu` | autenticado |
| GET, PUT, DELETE | `/api/usuarios/eu/whatsapp` | PROFESSOR (RF83) |

### 2.2 `jornada` — trilha, fases, etapas, orientação

- Entidades: `Fase`, `Etapa`, `Jornada`, `ProgressoEtapa`, `Orientacao`,
  `AnexoDaOrientacao`.
- Enums: `EstadoProgressoEtapa` (os cinco estados da seção 10 do CLAUDE.md) e
  `TipoProducao` (`TEXTO_CURTO`, `TEXTO_RICO`, `ARQUIVOS`).
- A máquina de estados vive em `ProgressoEtapa`, com `TransicaoInvalidaException`.
  Inclui a transição `APROVADA → EM_ANALISE` ao submeter nova versão de item já
  aprovado.
- `ProgressoEtapa` tem `versao_otimista` (lock otimista), para o caso de dois envios
  concorrentes na mesma etapa.
- A conclusão de uma fase publica `FaseConcluidaEvent`, que mora em `api/evento/`
  por ser contrato público.
- `JornadaFacade` expõe `obterOuIniciarJornada`, `obterEtapa`,
  `listarEtapasDaFase`, `registrarEnvio`, `listarEtapasEmAnalise` e
  `registrarAvaliacao`.
- Catálogo semeado em `SeedCatalogoLocal`: cinco fases, com etapas só nas fases 1 e 2.

**Endpoints**

| Método | Rota | Papel | RF |
|---|---|---|---|
| GET | `/api/jornada` | ALUNO | RF09, RF12 |
| GET | `/api/jornada/fases/{faseId}` | ALUNO | RF10, RF13 |
| GET | `/api/professor/fases` | PROFESSOR | RF10, RF13 |
| PUT | `/api/professor/fases/{faseId}/orientacao` | PROFESSOR | RF10, RF13 |
| POST | `/api/professor/fases/{faseId}/orientacao/anexos` | PROFESSOR | RF10, RF13 |
| DELETE | `/api/professor/fases/{faseId}/orientacao/anexos/{arquivoId}` | PROFESSOR | RF10, RF13 |

### 2.3 `submissao` — produção do aluno e parecer do professor

- `Submissao` é imutável e versionada (`numeroVersao`), com `FormatoConteudo`
  gravado no momento do envio — não deduzido da etapa, porque a etapa é
  configurável e pode mudar depois.
- Três formatos aceitos:
  - `TEXTO_CURTO` — o título da Fase 1;
  - `TEXTO_RICO` — Delta do Quill, validado por `ConteudoRico`, que extrai o texto
    simples para contar caracteres (ADR-004);
  - `ARQUIVOS` — PDFs em `sub_submissao_arquivo`. Aqui `tamanhoMinimo` e
    `tamanhoMaximo` da etapa contam **arquivos**, não caracteres (mínimo 3,
    máximo 10 na Fase 2).
- `Feedback` — um por submissão (`UNIQUE`), decisão `APROVADO` ou
  `REVISAO_NECESSARIA`, comentário obrigatório na revisão.
- **Regra 4 ("valor do momento")** implementada em um único método:
  `SubmissaoService.valorDoMomento`, exposto pela `SubmissaoFacade`. O histórico
  marca `valorDoMomento = true` em exatamente uma submissão.
- A aprovação publica `SubmissaoAprovadaEvent`, também em `api/evento/`.
- `VerificacaoVinculoProfessorAluno` é o ponto único da regra "este professor pode
  avaliar este aluno", e consulta a `TurmaFacade` (ADR-006). É o único arquivo de
  `submissao` que conhece `turma`. A fila de pendentes e o detalhe de uma
  submissão passam pela mesma regra — sem isso, o id na URL abriria o trabalho de
  aluno de outra turma.

**Endpoints**

| Método | Rota | Papel | RF |
|---|---|---|---|
| GET | `/api/jornada/etapas/{etapaId}/submissoes` | ALUNO | RF25 |
| POST | `/api/jornada/etapas/{etapaId}/submissoes` | ALUNO | RF24 |
| POST | `/api/jornada/etapas/{etapaId}/arquivos` | ALUNO | RF20 |
| POST | `/api/jornada/etapas/{etapaId}/submissoes/arquivos` | ALUNO | RF20, RF24 |
| GET | `/api/avaliacao/pendentes` | PROFESSOR | RF26 |
| GET | `/api/avaliacao/avaliadas` | PROFESSOR | RF26 |
| GET | `/api/avaliacao/submissoes/{submissaoId}` | PROFESSOR | RF27 |
| POST | `/api/avaliacao/submissoes/{submissaoId}/feedback` | PROFESSOR | RF27, RF28 |

### 2.4 `arquivo` — PDFs e anexos

- Armazenamento em filesystem local (ADR-003), metadado em `arq_arquivo`.
- `OrigemArquivo` distingue `ANEXO_ORIENTACAO` (material do professor, pode ser
  excluído) de `PRODUCAO_ALUNO` (parte de submissão, **nunca** excluído).
- Download de produção de aluno exige professor **da turma dele**: a entidade
  decide (`podeSerBaixadoPor`) e o service resolve o vínculo pela `TurmaFacade`.
- `ArquivoService.remover` recusa apagar arquivo citado em alguma submissão.
- 50 MB por arquivo, um arquivo por requisição (`max-request-size: 55MB`).

| Método | Rota | Papel | RF |
|---|---|---|---|
| GET | `/api/arquivos/{arquivoId}` | autenticado | RF10, RF13, RF20 |

### 2.5 `gamificacao` — XP, níveis e emblemas

Dono do XP desde o ADR-005. Nenhum módulo o chama: ele **reage a eventos**.

- `OuvinteDeSubmissaoAprovada` e `OuvinteDeFaseConcluida`, ambos com
  `@TransactionalEventListener` + `@Transactional(REQUIRES_NEW)` — a fase
  `AFTER_COMMIT` roda fora da transação original, e sem `REQUIRES_NEW` a escrita
  seria descartada em silêncio.
- `CreditoXp` é um livro-razão: uma linha por crédito, com
  `UNIQUE (jornada_id, origem, origem_id)`. É essa restrição que garante que
  reaprovar uma etapa **não** credita XP duas vezes.
- `Pontuacao` materializa total e nível (lock otimista).
- `TabelaDeNiveis` — cinco níveis configuráveis em banco (Iniciante → Cientista).
- `Emblema` / `EmblemaConquistado` — cinco emblemas, um por fase concluída.
- Subida de nível publica `SubidaDeNivelEvent`; o aviso vai para o sino, no módulo
  `notificacao` (JC0086). A antiga `gam_notificacao_nivel` foi removida na V24.

| Método | Rota | Papel | RF |
|---|---|---|---|
| GET | `/api/gamificacao/conquistas` | ALUNO | RF06, RF07, RF35, RF77 |
| GET | `/api/gamificacao/fases/{faseId}/beneficios` | ALUNO | RF13, RF77 |
| GET, POST | `/api/professor/beneficios` | PROFESSOR | RF76 |
| PUT, DELETE | `/api/professor/beneficios/{id}` | PROFESSOR (dono) | RF76 |
| POST | `/api/professor/beneficios/{id}/desativacao` · `/reativacao` | PROFESSOR (dono) | RF76 |
| POST, DELETE | `/api/professor/beneficios/{id}/anexo` | PROFESSOR (dono) | RF76 |
| GET | `/api/professor/beneficios/{id}/concessoes` | PROFESSOR (dono) | RF78 |
| POST, DELETE | `/api/professor/beneficios/{id}/concessoes/{concessaoId}/uso` | PROFESSOR (dono, ensina o aluno) | RF78 |
| POST, DELETE | `/api/professor/beneficios/{id}/resgate-por-whatsapp` | PROFESSOR (dono) | RF84 |

### 2.6 `turma` — vínculo professor-aluno

Dono da regra 6 desde o ADR-006. Depende **só** de `identidade`; nenhum outro
módulo pode ser importado daqui, e `TurmaSemDependenciasTest` falha se for.

- `Turma` (nome, código único, período, professor responsável) e `Matricula`, com
  `EstadoMatricula` (`ATIVA`/`INATIVA`). Desmatricular não apaga a linha.
- Um aluno tem no máximo **uma** matrícula ativa, garantido por índice único
  parcial no Postgres (`WHERE estado = 'ATIVA'`). Um professor tem N turmas.
- Matricular é pelo id do aluno, escolhido na lista de alunos sem matrícula ATIVA
  (RF75, JC0077), que `turma` monta cruzando `IdentidadeFacade.listarAlunos()` com as
  próprias matrículas, sem JOIN entre módulos. Só usuário com papel `ALUNO` entra; dois
  professores matriculando o mesmo aluno ao mesmo tempo dão 409, não 500.
- `TurmaFacade` expõe três respostas de vínculo — `professorEnsinaAluno`,
  `listarAlunosDoProfessor`, `alunoTemTurmaAtiva` — e nenhum DTO de turma.
- **Sem turma não há jornada:** `JornadaService` exige matrícula ativa, e os
  endpoints do aluno respondem 409 até um professor matriculá-lo.

| Método | Rota | Papel | RF |
|---|---|---|---|
| POST | `/api/professor/turmas` | PROFESSOR | RF03 |
| GET | `/api/professor/turmas` | PROFESSOR | RF03 |
| GET | `/api/professor/turmas/{turmaId}` | PROFESSOR (dono) | RF03 |
| GET | `/api/professor/turmas/alunos-sem-turma` | PROFESSOR | RF75 |
| POST | `/api/professor/turmas/{turmaId}/matriculas` | PROFESSOR (dono) | RF03, RF75 |
| DELETE | `/api/professor/turmas/{turmaId}/matriculas/{alunoId}` | PROFESSOR (dono) | RF03 |
| GET | `/api/aluno/turmas` | ALUNO | RF03 |

### 2.7 `comum`

- `GlobalExceptionHandler` (`@RestControllerAdvice`) devolvendo RFC 7807
  (`ProblemDetail`).
- Exceções: `RecursoNaoEncontradoException`, `ConflitoDeEstadoException`,
  `RequisicaoInvalidaException`, `CredenciaisInvalidasException`.
- `CorsConfig`, lendo `jornada.cors.origens` do `application.yml`.

---

## 3. Banco de dados

`ddl-auto: validate`, 14 migrations Flyway.

| Migration | O que faz |
|---|---|
| V1 | `idt_usuario` |
| V2 | `jrn_fase`, `jrn_etapa` |
| V3 | `jrn_jornada`, `jrn_progresso_etapa` |
| V4 | `jrn_orientacao` |
| V5 | `sub_submissao` |
| V6 | `sub_feedback` |
| V7 | `arq_arquivo` |
| V8 | `jrn_orientacao_anexo` — vários anexos por orientação |
| V9 | `sub_submissao` ganha `formato`; cria `sub_submissao_arquivo` |
| V10 | `arq_arquivo.origem` |
| V11 | tabelas de gamificação + carga de níveis e emblemas |
| V12 | `jrn_etapa.obrigatoria` |
| V13 | derruba `jrn_jornada.xp_total`, migrando o XP para o livro-razão |
| V14 | `trm_turma`, `trm_matricula` + índice único parcial de matrícula ativa |

Nenhuma foreign key cruza fronteira de módulo: `arquivo_id`, `jornada_id` e
`aluno_id` são UUIDs opacos, resolvidos por Facade.

---

## 4. Frontend (Angular standalone + signals)

### Telas do aluno
- `dashboard` — trilha com as cinco fases
- `conquistas` — barra de nível, XP e grade de emblemas
- `minha-turma` — turma, professor responsável e data da matrícula
- `sem-turma` — a tradução do 409 para quem ainda não foi matriculado (fora do Shell)
- `fase-introducao` — orientação do professor e anexos
- `missao` — passo da missão interativa (**placeholder**, ver seção 6)
- `tarefa-escrita` — editor rico (Quill/Delta) com a conversa da etapa ao lado
- `tarefa-arquivos` — envio dos PDFs de referência
- `resultado-etapa` — feedback do professor
- `historico-etapa` — todas as versões submetidas

### Telas do professor
- `fila-avaliacao` — pendentes e já avaliadas, em abas
- `avaliar-submissao` — parecer com o histórico do aluno em thread
- `publicar-orientacao` — texto da orientação e gestão de anexos
- `turmas` — criar turma, ver matriculados, matricular por e-mail e desmatricular

### Núcleo
- `api.ts` e um serviço por módulo (`jornada`, `submissao`, `avaliacao`, `arquivo`,
  `orientacao`, `gamificacao`)
- `auth-service`, `token-interceptor`, `erro-http-interceptor`
- `papel-guard` (`exigePapel`) aplicado na rota-mãe: `/aluno/**` exige ALUNO,
  `/professor/**` exige PROFESSOR. `/sem-turma` fica fora do Shell e exige ALUNO
- `erro-http-interceptor` trata 401 e o 409 de `ALUNO_SEM_TURMA`, que pode vir de
  qualquer rota do aluno — a checagem é pelo campo `codigo` do ProblemDetail,
  nunca pelo texto da mensagem
- `modelos.ts` — espelho TypeScript de cada DTO do backend

### Componentes compartilhados
`botao`, `cartao`, `campo-texto`, `badge-estado`, `stepper`, `editor-rico`
(+ `toolbar-academica`), `visualizador-rico`, `producao-submissao`,
`conversa-etapa`, além do `shell` de layout.

---

## 5. Testes

- **Backend:** 195 `@Test` em 34 classes. Domínio testado puro (sem Spring),
  controllers com `@WebMvcTest`. Maior concentração em `SubmissaoServiceTest` (23),
  `ProgressoEtapaTest` (11) e `ConteudoRicoTest` (11).
- **Frontend:** 53 `it()` em 9 specs (cadastro, tarefa-escrita, fila de avaliação,
  avaliar submissão, passos da fase, campo-texto, app, turmas e o
  erro-http-interceptor, que prende a tradução do 409).

---

## 6. O que ainda não existe

1. **Missão em RPG Paper Maker** — a tela existe e a navegação
   (introdução → missão → escrita) está pronta, mas o `<iframe>` e o `postMessage`
   ainda não entraram. Avançar para a escrita não depende de concluir a missão.
2. **Fases 3, 4 e 5** — cadastradas no catálogo, sem etapas. Aparecem na trilha,
   mas não têm nada a submeter.
3. **Módulo `artigo` / exportação LaTeX** — investigado no ADR-001 (status
   *proposto*), sem código de produção.
4. **Módulos `biblioteca` e `comunidade`** — apenas `package-info.java`.
5. **`docs/requisitos.md`** — citado no CLAUDE.md, mas ausente do repositório. Os
   códigos RF vivem hoje só no Javadoc dos controllers.

---

## 7. Decisões arquiteturais registradas

| ADR | Assunto | Status |
|---|---|---|
| ADR-001 | Geração do artigo final em LaTeX (padrão SBC) | proposto |
| ADR-002 | Integração do RPG Paper Maker via iframe | aceito, com ressalva (RNF04) |
| ADR-003 | Armazenamento de arquivos em filesystem local | aceito |
| ADR-004 | Delta como formato do texto rico | aceito |
| ADR-005 | `gamificacao` como dona do XP, alimentada por eventos | aceito |
| ADR-006 | `turma` como dona do vínculo professor-aluno | aceito |

---

## 8. Ambiente

- Postgres via `docker-compose.yml` (porta **5433** na máquina local).
- Scripts `subir.ps1` e `reset-demo.ps1` para PowerShell.
- Perfis: `local` (catálogo + usuários de teste) e `demo` (carga de demonstração,
  com orientação e submissões já criadas).
- Backend em `http://localhost:8080`, frontend em `http://localhost:4200`.
