# Endpoints da API REST — Jornada Científica

**Levantado em:** 27/10/2026, a partir dos controllers do commit `a346bf0`
**Base:** `http://localhost:8080` (na implantação local; ver `manual-de-implantacao.md`)

Esta lista reúne todas as rotas do backend, com quem pode chamar cada uma e o requisito
que ela atende. Os RFs vêm do Javadoc de cada método de controller (CLAUDE.md §6,
"Rastreabilidade acadêmica"). Quando o método não cita RF, a coluna mostra o requisito
que a matriz de `requisitos.md` associa à rota.

---

## 1. Convenções

### 1.1 Autenticação

- O login (`POST /api/auth/login`) e o cadastro (`POST /api/auth/cadastro`) devolvem
  `{ token, usuario }`, onde `usuario` é `{ id, nomeCompleto, emailInstitucional, papel }`.
- Toda outra chamada leva o token no cabeçalho `Authorization: Bearer <token>`.
- O token é um JWT assinado, sem sessão no servidor (`STATELESS`). A validade vem de
  `jornada.jwt.expiracao-minutos` (120 minutos no perfil `local`).
- Só três rotas dispensam o token: login, cadastro e `GET /api/fases/apresentacao`. A
  tela de cadastro usa esta última para mostrar as fases antes de a pessoa ter conta.
- O CORS aceita a origem configurada em `jornada.cors.origens` (`http://localhost:4200`
  por padrão).

### 1.2 Quem pode chamar

A coluna **Quem chama** reflete o `@PreAuthorize` de cada método (ou da classe):

| Valor | Significado |
|---|---|
| Público | Sem token |
| Autenticado | Qualquer usuário com token válido |
| Aluno | Só papel `ALUNO` |
| Professor | Só papel `PROFESSOR` |
| Aluno, Professor | Os dois papéis |

O papel é só a primeira barreira. O **dono** do recurso é conferido no serviço. Por exemplo:

- o professor só avalia submissões de alunos das turmas dele (`VerificacaoVinculoProfessorAluno`);
- o aluno só lê a própria jornada (o id sai do token, nunca da URL);
- só o autor ou um professor apaga uma postagem;
- o download de arquivo confere se quem pede tem direito àquele arquivo.

Essa conferência é a regra 6 do CLAUDE.md §2.

### 1.3 Erros

Todo erro sai no formato RFC 7807 (`application/problem+json`), montado em
`comum/api/GlobalExceptionHandler`. A mensagem vem em português.

| Status | Quando |
|---|---|
| 400 | Corpo inválido (Bean Validation; cada campo errado vira uma propriedade da resposta), regra de negócio recusada, JSON quebrado, UUID ou parâmetro malformado |
| 401 | Sem token, token inválido ou expirado, credenciais erradas no login |
| 403 | Papel errado, ou o usuário não é dono do recurso |
| 404 | Recurso ou rota inexistente |
| 405 | Método HTTP errado para a rota |
| 409 | Conflito de estado (por exemplo `FASE_BLOQUEADA`, que vem na propriedade `codigo`) ou edição simultânea (trava otimista) |
| 415 | Tipo de conteúdo não aceito |
| 500 | Erro inesperado, registrado no log com método e rota |

### 1.4 Envio de arquivos

As rotas que recebem arquivo usam `multipart/form-data`:

- produção do aluno;
- anexo de orientação;
- material da biblioteca;
- figura;
- foto de perfil;
- anexo de benefício.

O limite geral é de 50 MB por arquivo e 55 MB por requisição (`application.yml`). Algumas
rotas têm limite próprio menor: a foto de perfil, por exemplo, aceita até 2 MB.

---

## 2. Resumo

**91 endpoints** em 19 controllers: GET 42 · POST 22 · PUT 15 · DELETE 12.

| Módulo | Endpoints |
|---|---:|
| [`identidade`](#identidade) | 10 |
| [`turma`](#turma) | 7 |
| [`jornada`](#jornada) | 9 |
| [`submissao`](#submissao) | 8 |
| [`arquivo`](#arquivo) | 4 |
| [`artigo`](#artigo) | 7 |
| [`gamificacao`](#gamificacao) | 21 |
| [`notificacao`](#notificacao) | 4 |
| [`biblioteca`](#biblioteca) | 12 |
| [`comunidade`](#comunidade) | 9 |
| **Total** | **91** |

| Quem pode chamar | Endpoints |
|---|---:|
| Público | 3 |
| Autenticado | 7 |
| Aluno | 20 |
| Professor | 45 |
| Aluno, Professor | 16 |

Dois endpoints não atendem um RF documentado: `GET` e `PUT /api/usuarios/eu/perfil-academico`.
Eles guardam o curso do aluno e foram acrescentados durante o desenvolvimento, sem
requisito próprio.

---

## 3. Endpoints por módulo

A ordem dos módulos segue o caminho do usuário: conta, turma, jornada, envio, avaliação,
artigo e recompensas. Depois vêm os módulos de apoio.

<a id="identidade"></a>

### Identidade: conta, login e perfil

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `POST` | `/api/auth/login` | Público | Autentica aluno ou professor por e-mail institucional e senha, devolvendo um JWT. | RF02 |
| `POST` | `/api/auth/cadastro` | Público | Cria a conta de um novo aluno e já devolve o JWT dele, para a tela de cadastro seguir direto para a jornada. | RF01 |
| `GET` | `/api/usuarios/eu` | Autenticado | Retorna os dados do usuário autenticado (aluno ou professor): o nome que o menu mostra. | RF05 |
| `PUT` | `/api/usuarios/eu/senha` | Autenticado | Troca a senha do usuário autenticado, confirmando a senha atual. | RF59 |
| `PUT` | `/api/usuarios/eu/nome` | Autenticado | Troca o nome completo do usuário autenticado, aluno ou professor. O e-mail institucional não muda por aqui nem por nenhuma outra rota. Devolve o usuário atualizado, para o menu trocar o nome sem novo login. | RF48, RF57, RF60 |
| `GET` | `/api/usuarios/eu/whatsapp` | Professor | O telefone de WhatsApp do professor autenticado, ou nulo. | RF83 |
| `PUT` | `/api/usuarios/eu/whatsapp` | Professor | Cadastra ou troca o telefone de WhatsApp, com ou sem máscara. | RF83 |
| `DELETE` | `/api/usuarios/eu/whatsapp` | Professor | Remove o telefone de WhatsApp. | RF83 |
| `GET` | `/api/usuarios/eu/perfil-academico` | Aluno | Curso do aluno autenticado. | — |
| `PUT` | `/api/usuarios/eu/perfil-academico` | Aluno | Cadastra ou troca o curso do aluno. | — |

<a id="turma"></a>

### Turma: turmas e matrículas

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/aluno/turmas` | Aluno | As turmas em que o aluno está matriculado hoje. | RF87 |
| `POST` | `/api/professor/turmas` | Professor | Cria uma turma para o professor autenticado. | RF87 |
| `GET` | `/api/professor/turmas` | Professor | As turmas deste professor, da mais recente para a mais antiga. | RF87 |
| `GET` | `/api/professor/turmas/{turmaId}` | Professor | Uma turma com a lista de alunos matriculados. | RF87 |
| `GET` | `/api/professor/turmas/alunos-sem-turma` | Professor | Alunos cadastrados que não estão em turma nenhuma, para o professor matricular com um clique. | RF75 |
| `POST` | `/api/professor/turmas/{turmaId}/matriculas` | Professor | Matricula na turma um aluno escolhido na lista de alunos sem turma. | RF75, RF87 |
| `DELETE` | `/api/professor/turmas/{turmaId}/matriculas/{alunoId}` | Professor | Desmatricula um aluno. | RF87 |

<a id="jornada"></a>

### Jornada: trilha, fases e orientações

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/fases/apresentacao` | Público | As fases em ordem, com os nomes das etapas, para o painel da tela de cadastro. Os nomes vêm do banco, como o resto do conteúdo das fases (RNF14). | RF01 |
| `GET` | `/api/jornada` | Aluno | Trilha do aluno: as 5 fases com estado e progresso, indicando quais estão desbloqueadas e qual delas o aluno retoma agora. | RF09, RF11, RF12 |
| `GET` | `/api/jornada/fases/{faseId}` | Aluno | Detalhe de uma fase: orientação do professor com anexo, etapas em ordem, estado e liberação de cada etapa, qual delas é a atual, e progresso do aluno. Fase ainda bloqueada não entrega conteúdo nenhum (409 FASE_BLOQUEADA). | RF10, RF12, RF13, RF25 |
| `GET` | `/api/professor/fases` | Professor | As fases do catálogo com a orientação que o professor já publicou em cada uma, incluindo a lista de anexos. | RF13 |
| `PUT` | `/api/professor/fases/{faseId}/dicas` | Professor | Troca as dicas das etapas da fase (o quadro "Dicas para esta produção" do aluno). Dica em branco deixa a etapa sem o quadro. | RF22 |
| `PUT` | `/api/professor/fases/{faseId}/nomes` | Professor | Troca o nome da fase e os das etapas dela. Qualquer professor pode, porque a trilha é uma só para todas as turmas. | RF90 |
| `PUT` | `/api/professor/fases/{faseId}/orientacao` | Professor | Publica ou revisa o texto da orientação de uma fase. | RF13 |
| `POST` | `/api/professor/fases/{faseId}/orientacao/anexos` | Professor | Acrescenta um ou mais anexos à orientação da fase. | RF13 |
| `DELETE` | `/api/professor/fases/{faseId}/orientacao/anexos/{arquivoId}` | Professor | Exclui um anexo da orientação. | RF13 |

<a id="submissão"></a>

### Submissão e avaliação

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/avaliacao/pendentes` | Professor | Submissões aguardando parecer, as que esperam há mais tempo primeiro, com o nome do aluno e o tempo de espera. | RF26 |
| `GET` | `/api/avaliacao/avaliadas` | Professor | Pareceres que o professor autenticado já registrou, do mais recente para o mais antigo — a contrapartida da fila de pendentes. | RF26 |
| `GET` | `/api/avaliacao/submissoes/{submissaoId}` | Professor | Uma submissão específica com todo o histórico do aluno naquela etapa, para o professor avaliar a evolução e não só a tentativa isolada. | RF27 |
| `POST` | `/api/avaliacao/submissoes/{submissaoId}/feedback` | Professor | Registra o parecer do professor sobre a submissão: aprova ou pede revisão, e move o estado da etapa, e o aluno é avisado no sino. | RF27, RF28, RF29 |
| `GET` | `/api/jornada/etapas/{etapaId}/submissoes` | Aluno | Histórico de versões do aluno na etapa, da mais recente para a mais antiga, com o feedback de cada uma e o valor do momento marcado. | RF69 |
| `POST` | `/api/jornada/etapas/{etapaId}/submissoes` | Aluno | Submete uma nova produção do aluno para avaliação do professor, que é avisado no sino. | RF24, RF80 |
| `POST` | `/api/jornada/etapas/{etapaId}/arquivos` | Aluno | Sobe um arquivo da produção do aluno e devolve o metadado dele. | RF88 |
| `POST` | `/api/jornada/etapas/{etapaId}/submissoes/arquivos` | Aluno | Submete os arquivos de referência do aluno para avaliação do professor, que é avisado no sino. | RF24, RF80, RF88 |

<a id="arquivo"></a>

### Arquivo: downloads e foto de perfil

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/arquivos/{arquivoId}` | Autenticado | Baixa o conteúdo de um arquivo. | RF13, RF88 |
| `PUT` | `/api/arquivos/fotos-de-perfil/eu` | Autenticado | Envia ou troca a própria foto (PNG ou JPEG, até 2 MB); a anterior e apagada. | RF58 |
| `DELETE` | `/api/arquivos/fotos-de-perfil/eu` | Autenticado | Remove a própria foto; a tela volta a mostrar as iniciais. | RF58 |
| `GET` | `/api/arquivos/fotos-de-perfil/{usuarioId}` | Autenticado | A foto de qualquer usuário, para quem estiver logado; 404 sem foto. | RF58 |

<a id="artigo"></a>

### Artigo final

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/artigo/edicao-final` | Aluno | Rascunho da edição final: o artigo inteiro, uma seção por etapa de origem, com o texto de onde o aluno parou e o valor atual da origem para reimportar. O envio usa o endpoint de submissão comum. | RF86 |
| `GET` | `/api/artigo/preview` | Aluno | Pré-visualização do artigo até a fase pedida (`?fase=1..5`), montada pelo valor do momento de cada etapa. ADR-011. | RF86 |
| `GET` | `/api/artigo/exportacao` | Aluno | Baixa o artigo em LaTeX (`.zip` para abrir no Overleaf), pelo botão do preview da Fase 5 (JC0126). O `.tex` usa a classe `article`, sem o template SBC (ADR-001, seção 11). | RF86 |
| `GET` | `/api/artigo/referencias` | Aluno | Referências bibliográficas cadastradas pelo aluno, usadas nas citações numéricas. ADR-012. | RF86 |
| `POST` | `/api/artigo/referencias` | Aluno | Cadastra uma referência bibliográfica estruturada. ADR-012. | RF86 |
| `GET` | `/api/artigo/etapas/{etapaId}/figuras` | Aluno | Figuras que o aluno enviou para a etapa, para inserir no texto. | RF86 |
| `POST` | `/api/artigo/etapas/{etapaId}/figuras` | Aluno | Envia uma figura (imagem com legenda) para a etapa; vai junto na exportação LaTeX. | RF86 |

<a id="gamificacao"></a>

### Gamificação: conquistas, benefícios, medalhas e frase

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/gamificacao/fases/{faseId}/beneficios` | Aluno | O que o aluno ganha ao concluir a fase, e o que ele já ganhou nela. | RF13, RF77 |
| `GET` | `/api/gamificacao/conquistas` | Aluno | XP total, nível atual com a barra de progresso para o próximo, emblemas obtidos e bloqueados, e os benefícios ganhos. | RF06, RF07, RF35, RF77 |
| `GET` | `/api/professor/beneficios` | Professor | Os benefícios do professor autenticado. | RF76 |
| `POST` | `/api/professor/beneficios` | Professor | Cadastra um benefício para uma fase, já ativo e sem anexo. | RF76 |
| `PUT` | `/api/professor/beneficios/{beneficioId}` | Professor | Edita fase, título e descrição. | RF76 |
| `POST` | `/api/professor/beneficios/{beneficioId}/desativacao` | Professor | Desativa: para de valer para as concessões novas. | RF76 |
| `POST` | `/api/professor/beneficios/{beneficioId}/reativacao` | Professor | Reativa: volta a valer para as concessões novas. | RF76 |
| `DELETE` | `/api/professor/beneficios/{beneficioId}` | Professor | Apaga o benefício e o anexo dele. | RF76 |
| `POST` | `/api/professor/beneficios/{beneficioId}/anexo` | Professor | Põe ou troca o anexo (PDF, PNG ou JPEG). | RF76 |
| `DELETE` | `/api/professor/beneficios/{beneficioId}/anexo` | Professor | Tira o anexo e o apaga. | RF76 |
| `POST` | `/api/professor/beneficios/{beneficioId}/resgate-por-whatsapp` | Professor | Liga o botão "Agendar pelo WhatsApp" para quem ganhou este benefício. Exige telefone cadastrado (400 sem ele). Vale mesmo depois das concessões. | RF84 |
| `DELETE` | `/api/professor/beneficios/{beneficioId}/resgate-por-whatsapp` | Professor | Desliga o resgate pelo WhatsApp. | RF84 |
| `GET` | `/api/professor/beneficios/{beneficioId}/concessoes` | Professor | Quem recebeu o benefício e o estado de cada um. | RF78 |
| `POST` | `/api/professor/beneficios/{beneficioId}/concessoes/{concessaoId}/uso` | Professor | Marca que o aluno já usou o benefício. | RF78 |
| `DELETE` | `/api/professor/beneficios/{beneficioId}/concessoes/{concessaoId}/uso` | Professor | Desfaz uma marcação errada. | RF78 |
| `GET` | `/api/gamificacao/frase` | Aluno | As posições da frase da jornada, com o texto só nas fases que o aluno já concluiu (ADR-016). | RF89 |
| `GET` | `/api/professor/frase` | Professor | As fases em ordem, cada uma com o seu trecho da frase da jornada, ou vazio. | RF89 |
| `PUT` | `/api/professor/frase/fases/{faseId}` | Professor | Cria ou troca o trecho da frase da fase. Qualquer professor pode. | RF89 |
| `DELETE` | `/api/professor/frase/fases/{faseId}` | Professor | Deixa a fase sem trecho da frase. | RF89 |
| `GET` | `/api/professor/emblemas` | Professor | As medalhas das fases, com o nome atual. | RF90 |
| `PUT` | `/api/professor/emblemas/fase/{faseOrdem}` | Professor | Troca o nome da medalha da fase. Qualquer professor pode. | RF90 |

<a id="notificação"></a>

### Notificações

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `GET` | `/api/notificacoes` | Aluno, Professor | Notificações do usuário, mais recentes primeiro, uma página por vez. | RF79 |
| `GET` | `/api/notificacoes/nao-lidas` | Aluno, Professor | Quantas ainda não foram lidas: o contador do sino. | RF79 |
| `POST` | `/api/notificacoes/{notificacaoId}/lida` | Aluno, Professor | Marca uma notificação como lida, quando o usuário clica nela. | RF79 |
| `POST` | `/api/notificacoes/lidas` | Aluno, Professor | Marca todas as notificações do usuário como lidas. | RF79 |

<a id="biblioteca"></a>

### Biblioteca

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `POST` | `/api/biblioteca/materiais` | Professor | Publica material de apoio com seus metadados. | RF37, RF38 |
| `GET` | `/api/biblioteca/opcoes` | Aluno, Professor | Fases e categorias existentes para montar os filtros de Biblioteca. | RF38, RF50 |
| `GET` | `/api/biblioteca/materiais` | Aluno, Professor | Materiais visíveis ao aluno, com busca por título ou descrição e filtro por fase e categoria. | RF40, RF50 |
| `GET` | `/api/biblioteca/meus-materiais` | Professor | Lista materiais do professor, inclusive ocultos, para a gestão da Biblioteca. | RF37, RF38 |
| `GET` | `/api/biblioteca/materiais/recomendados` | Aluno | Materiais recomendados para a fase atual do aluno. | RF51 |
| `GET` | `/api/biblioteca/materiais/{materialId}/download` | Aluno, Professor | Baixa o arquivo do material e conta o download do aluno. | RF41, RF55 |
| `GET` | `/api/biblioteca/materiais/{materialId}/reproducao` | Aluno, Professor | Reproduz o vídeo na própria plataforma, sem baixar, e conta a visualização. | RF52, RF55 |
| `GET` | `/api/biblioteca/estatisticas` | Professor | Painel do professor: total, distribuição por fase e material mais acessado. | RF54, RF55 |
| `PUT` | `/api/biblioteca/materiais/{materialId}` | Professor | Edita título, fase associada e tipo de um material publicado. | RF56 |
| `PUT` | `/api/biblioteca/materiais/{materialId}/visibilidade` | Professor | Alterna o material entre Visível e Oculto, sem excluir. | RF53 |
| `PUT` | `/api/biblioteca/materiais/{materialId}/arquivo` | Professor | Substitui o arquivo de um material já publicado. | RF39 |
| `DELETE` | `/api/biblioteca/materiais/{materialId}` | Professor | Exclui um material publicado. | RF39 |

<a id="comunidade"></a>

### Comunidade

| Método | Rota | Quem chama | O que faz | RF |
|---|---|---|---|---|
| `POST` | `/api/comunidade/postagens` | Aluno, Professor | Cria uma postagem com título, fase relacionada e conteúdo. | RF42 |
| `GET` | `/api/comunidade/postagens` | Aluno, Professor | Lista as postagens em ordem cronológica decrescente. | RF43 |
| `GET` | `/api/comunidade/fases` | Aluno, Professor | Fases que podem ser escolhidas ao criar a postagem. | RF42 |
| `GET` | `/api/comunidade/postagens/{postagemId}` | Aluno, Professor | Mostra o conteúdo completo da postagem selecionada. | RF44 |
| `DELETE` | `/api/comunidade/postagens/{postagemId}` | Aluno, Professor | Exclui a postagem e os comentários dela. O autor exclui a própria; o professor exclui qualquer uma; outro usuário recebe 403. | RF46, RF47 |
| `PUT` | `/api/comunidade/postagens/{postagemId}/fixacao` | Professor | Fixa ou desafixa a postagem no topo do fórum. Só professor; aluno recebe 403. | RF61 |
| `POST` | `/api/comunidade/postagens/{postagemId}/comentarios` | Aluno, Professor | Comenta numa postagem, com texto de até 500 caracteres. | RF45, RF64 |
| `GET` | `/api/comunidade/postagens/{postagemId}/comentarios` | Aluno, Professor | Lista os comentários da postagem, do mais antigo para o mais recente. | RF45, RF65 |
| `DELETE` | `/api/comunidade/comentarios/{comentarioId}` | Aluno, Professor | Exclui um comentário. O autor exclui o próprio; o professor exclui qualquer um; outro usuário recebe 403. | RF46, RF47 |

---

## 4. Observações

- **Rotas de `DELETE` que não apagam.**
  - `DELETE .../matriculas/{alunoId}` encerra a matrícula, mas a linha continua no banco,
    para o histórico.
  - `DELETE .../concessoes/{concessaoId}/uso` desfaz a marcação de uso, e o registro
    também continua.
  - O verbo foi escolhido pelo efeito visto por quem chama.
- **Submissão não tem `PUT` nem `DELETE`.** Pela regra 1 do CLAUDE.md §2, toda correção é
  uma nova versão, enviada por `POST`.
- **Sem documentação interativa (Swagger/OpenAPI).** Ela exigiria uma dependência nova
  (`springdoc-openapi`), e esta lista cumpre o papel para a entrega.

## 5. Como atualizar esta lista

Ao criar ou mudar uma rota, acrescente a linha na tabela do módulo, com o mesmo RF citado
no Javadoc do método. Para conferir que nenhuma rota ficou de fora, compare a contagem com:

```powershell
cd backend\src\main\java
Select-String -Path (Get-ChildItem -Recurse -Filter *Controller.java) -Pattern '@(Get|Post|Put|Delete|Patch)Mapping' | Measure-Object
```
