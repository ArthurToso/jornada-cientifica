# Estado da implementação — Jornada Científica

Retrato do que existe no repositório, tirado do código em `backend/`, `frontend/` e
`docs/`. É um retrato do momento, não um plano. Para saber **qual requisito** cada parte
atende, use a matriz em [requisitos.md](requisitos.md); este arquivo responde **como o
sistema está montado**.

- **Referência:** `main` depois dos PRs #214 (edição final do artigo) e #215 (edição do nome)
- **Data do levantamento:** 24/10/2026
- **Substitui:** o retrato de 08/09/2026, que ainda listava `artigo`, `biblioteca` e
  `comunidade` como não implementados

---

## 1. Resumo em uma tela

| Módulo | Endpoints | Entidades | O que faz |
|---|---|---|---|
| `identidade` | 10 | 1 | Cadastro, login (JWT), papéis, nome, senha, WhatsApp do professor, curso do aluno |
| `turma` | 7 | 2 | Turmas, matrícula com estado, vínculo professor-aluno (ADR-006) |
| `jornada` | 7 | 6 | Fases, etapas, orientação do professor, progresso e máquina de estados da etapa |
| `submissao` | 8 | 3 | Submissão imutável e versionada, feedback, fila de avaliação, valor do momento |
| `arquivo` | 4 | 1 | PDFs, anexos e fotos no disco, metadado no banco (ADR-003) |
| `gamificacao` | 15 | 8 | XP (livro-razão), níveis, emblemas, benefícios do professor (ADR-005, ADR-009) |
| `notificacao` | 4 | 1 | Central de notificações; só escuta eventos (ADR-010) |
| `artigo` | 7 | 2 | Montagem do artigo, edição final por seção, preview e exportação LaTeX (ADR-001, ADR-011, ADR-012, ADR-014) |
| `biblioteca` | 12 | 1 | Materiais de apoio: envio, busca, recomendação, vídeo, visibilidade, estatísticas |
| `comunidade` | 9 | 2 | Fórum: postagens, comentários, moderação, fixação |
| `comum` | — | — | Exceções, `ProblemDetail` (RFC 7807), CORS |
| **Total** | **83** | **27** | |

**As cinco fases têm etapas cadastradas** e podem ser percorridas de ponta a ponta:

| Fase | Etapas |
|---|---|
| 1 | Título do Artigo |
| 2 | Artigos de Referência (3 a 5 PDFs), Introdução, Fundamentação Teórica |
| 3 | Metodologia |
| 4 | Resultados |
| 5 | Resumo, Conclusão, Palavras-chave, Edição final do artigo |

**O que ainda não existe:** os arquivos do vídeo narrativo (JC0132). A tela da missão já
toca o vídeo da fase (ADR-017), mas fica desligada até eles entrarem. A recuperação de senha por e-mail ficou fora do escopo da entrega (`requisitos.md`,
seção 1.5). Detalhes em `requisitos.md`, tabela 1.4.

---

## 2. Arquitetura

Monólito modular (ADR-007): cada pasta sob `br.ufpr.jornadacientifica` é um módulo, com
`api/`, `dominio/`, `aplicacao/`, `infra/` e uma `Facade` pública. Módulos conversam por
Facade (DTO) ou por evento de domínio publicado em `api/evento/`. Não há foreign key
entre tabelas de módulos diferentes.

### 2.1 Quem depende de quem

Dependências síncronas (Facade) e assíncronas (escuta de evento), tiradas dos imports:

| Módulo | Depende de |
|---|---|
| `identidade` | ninguém |
| `turma` | `identidade` (garantido por `TurmaSemDependenciasTest`) |
| `arquivo` | `identidade`, `turma` |
| `jornada` | `arquivo`, `identidade`, `turma` |
| `submissao` | `arquivo`, `artigo`, `identidade`, `jornada`, `turma` |
| `gamificacao` | `arquivo`, `identidade`, `jornada`, `submissao`, `turma` |
| `notificacao` | `gamificacao`, `submissao`, `turma` (só eventos) |
| `artigo` | `arquivo`, `identidade`, `jornada`, `submissao` |
| `biblioteca` | `arquivo`, `jornada` |
| `comunidade` | `identidade`, `jornada` |

`submissao` e `artigo` dependem um do outro: `submissao` usa a `ArtigoFacade` para
validar as citações de um texto, e `artigo` usa a `SubmissaoFacade` para ler o valor do
momento de cada seção.

**Exceção conhecida à regra de fronteira:** `jornada` (`ProfessorOrientacaoController`,
`SeedDemoOrientacao`) e `submissao` (`SubmissaoController`) importam o enum
`arquivo.dominio.OrigemArquivo`. Mantido assim por decisão de 14/10/2026 (prioridade
para o sistema funcionando).

### 2.2 Eventos de domínio

| Evento | Publica | Escuta |
|---|---|---|
| `SubmissaoRegistradaEvent` | `submissao` | `notificacao` (aviso ao professor) |
| `SubmissaoAprovadaEvent` | `submissao` | `gamificacao` (XP da etapa) |
| `SubmissaoAvaliadaEvent` | `submissao` | `notificacao` (aviso ao aluno) |
| `FaseConcluidaEvent` | `jornada` | `gamificacao` (XP da fase, emblema, benefícios) |
| `SubidaDeNivelEvent` | `gamificacao` | `notificacao` (aviso e pop-up de nível) |
| `BeneficioConcedidoEvent` | `gamificacao` | `notificacao` |
| `MatriculaRealizadaEvent` | `turma` | `notificacao` |

Os ouvintes usam `@TransactionalEventListener` com `@Transactional(REQUIRES_NEW)`: rodam
depois do commit de quem publicou, numa transação própria.

### 2.3 Regras de domínio do `CLAUDE.md` e onde moram

| Regra | Onde | Teste |
|---|---|---|
| 1. Submissão imutável | `Submissao` só tem fábricas e getters; nova tentativa é nova linha | `SubmissaoTest`, `SubmissaoServiceTest` |
| 2. Histórico permanente | sem `DELETE` de submissão ou feedback; arquivo de produção não se apaga | `ArquivoServiceTest` |
| 3. Aprovada volta para análise | `ProgressoEtapa` (transição `APROVADA → EM_ANALISE`) | `ProgressoEtapaTest` |
| 4. Valor do momento | `SubmissaoService.valorDoMomento`, exposto pela Facade | `SubmissaoServiceTest`, `MontagemArtigoServiceTest` |
| 5. Conteúdo das fases em banco | `jrn_fase`, `jrn_etapa` | `SeedCatalogoLocalTest` |
| 6. Papel em todo endpoint | `@PreAuthorize`; vínculo professor-aluno pela `TurmaFacade` | testes 401/403 dos controllers, `VerificacaoVinculoProfessorAlunoTest` |

---

## 3. Banco de dados

PostgreSQL 16, Flyway com `ddl-auto: validate`. **49 migrations** (V1 a V49). As últimas:

| Migration | O que faz |
|---|---|
| V35 | Perfil acadêmico do aluno (curso; a coluna `universidade` saiu na V48) |
| V36, V39, V40 | Referências bibliográficas, figuras e tipos de referência do artigo |
| V37, V38 | Palavras-chave e edição final na Fase 5 |
| V41 | Título da Fase 1 passa a usar o editor rico |
| V42–V44 | Fórum: postagens, comentários, fixação |
| V45 | Foto de perfil |
| V46 | Arquivo guarda caminho relativo (backup e restauração) |
| V47 | Formato `ARTIGO_FINAL` e edição final por seção (ADR-014) |
| V48 | Remove a coluna `universidade` do usuário (afiliação fixa na UFPR) |
| V49 | Critério de XP de etapas, fases e níveis (ADR-015) |

Cada módulo prefixa as próprias tabelas: `idt_`, `trm_`, `jrn_`, `sub_`, `arq_`, `gam_`,
`ntf_`, `art_`, `bib_`, `com_`.

---

## 4. Frontend

Angular standalone com signals, 37 rotas. Guard por papel na rota-mãe: `/aluno/**` exige
ALUNO e `/professor/**` exige PROFESSOR.

- **Aluno:** dashboard (mapa da trilha), introdução da fase, missão (vídeo da fase),
  escrita, envio de PDFs, edição final do artigo, resultado, histórico, preview do
  artigo, conquistas, minha turma, biblioteca, comunidade, notificações, configurações.
- **Professor:** fila de avaliação, avaliar submissão, orientações, turmas, benefícios,
  biblioteca, comunidade, notificações, configurações.
- **Sem shell:** login, cadastro e "sem turma".
- **Identidade visual:** tema espacial escuro e claro, tokens por função em
  `_tokens.scss` (ADR-008, `design.md`).

---

## 5. Testes

| Lado | Testes | Como |
|---|---|---|
| Backend | 623 | JUnit 5 + AssertJ. Domínio testado puro, sem Spring; controllers com `@WebMvcTest` e service mockado |
| Frontend | 307 | Jasmine + Karma (`ng test`) |

Não há teste automatizado contra um Postgres real: as migrations são conferidas subindo
o backend no perfil `local`.

---

## 6. Decisões registradas

| ADR | Assunto | Status no arquivo |
|---|---|---|
| 001 | Geração do artigo em LaTeX | aceito em parte: LaTeX comum, sem o template SBC (03/11/2026) |
| 002 | RPG Paper Maker em `<iframe>` com `postMessage` | substituído pelo ADR-017 |
| 003 | Arquivos no disco, caminho no banco | aceito, obrigação de backup |
| 004 | Delta do Quill como formato do texto rico | aceito |
| 005 | `gamificacao` é dona do XP | aceito |
| 006 | `turma` é dona do vínculo professor-aluno | aceito |
| 007 | Monólito modular | aceito (retroativo) |
| 008 | Identidade visual | aceito |
| 009 | Benefícios na `gamificacao` | aceito |
| 010 | Central de notificações | aceito |
| 011 | Preview interno e exportação autossuficiente | aceito |
| 012 | Citações numéricas do artigo | aceito |
| 013 | Foto de perfil no módulo `arquivo` | aceito |
| 014 | Artigo final como documento próprio | aceito |
| 015 | Critério de cálculo do XP | aceito |
| 016 | Frase da jornada na `gamificacao` | aceito |
| 017 | Vídeo narrativo no lugar do jogo | aceito |

---

## 7. Ambiente

- Postgres via `docker-compose.yml`, na porta **5433** da máquina local.
- Scripts PowerShell na raiz: `subir.ps1`, `reset-demo.ps1`, `backup.ps1`,
  `restaurar.ps1`, `verificar-arquivos.ps1`.
- Perfis Spring: `local` (catálogo e usuários de teste) e `demo` (carga de
  demonstração).
- Backend em `http://localhost:8080`, frontend em `http://localhost:4200`.
- Não há ambiente implantado: HTTPS, disponibilidade e carga (RNF09, RNF15, RNF16)
  dependem dele.
