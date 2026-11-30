# Requisitos — Jornada Científica

Matriz de rastreabilidade entre a especificação e o código. É a base da seção de
resultados do artigo: para cada requisito, diz se está implementado, onde e qual teste
o cobre.

- **Especificação:** [requisitos-originais-v1.1.md](requisitos-originais-v1.1.md) (RF01–RF65,
  RNF01–RNF16), mais os requisitos pedidos pelos professores nas reuniões de orientação
  (RF75–RF91, Parte 4).
- **Conferido contra o código em:** 24/10/2026, `main` depois dos PRs #214 e #215.
- **Retrato técnico do mesmo dia:** [estado-da-implementacao.md](estado-da-implementacao.md).
- **Testes nesse ponto:** 621 no backend (`mvnw test`), 307 no frontend (`ng test`).

**Situação:** ✅ implementado · 🟡 parcial · ⏳ pendente · ⛔ descartado por decisão.
A coluna **Código** traz a rota da API ou a tela do Angular; **Testes** traz as classes
que cobrem o requisito (backend em `*Test.java`, frontend em `*.spec.ts`); "—" quer dizer
que o requisito funciona na tela mas não tem teste automatizado específico.

---

## Parte 1 — Matriz de rastreabilidade

### 1.1 Requisitos funcionais da especificação (RF01–RF65)

#### Acesso e conta

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF01 | Cadastro com e-mail institucional e senha | ✅ | `POST /api/auth/cadastro` · tela `/cadastro` (as fases vêm de `GET /api/fases/apresentacao`) | `AuthControllerTest`, `CadastroServiceTest`, `cadastro.spec` |
| RF02 | Autenticação por e-mail e senha | ✅ | `POST /api/auth/login` · tela `/login` | `AuthControllerTest`, `JwtServiceTest` |
| RF03 | Recuperação de senha por e-mail | ⛔ | — | Fora do escopo da entrega (03/11/2026, issue JC0062 #73 fechada): exige servidor SMTP, dependência nova e ambiente de implantação, que não está definido. Enquanto isso, a senha é redefinida pelo banco (`manual-de-implantacao.md`, seção 8.1). Alternativa sem e-mail registrada como trabalho futuro (seção 1.5) |
| RF04 | Encerrar a sessão em "Sair" | ✅ | Botão Sair do menu (`shell.ts`) | — |
| RF05 | Nome, nível e XP do usuário sempre visíveis | ✅ | `GET /api/usuarios/eu`, `GET /api/gamificacao/conquistas` · menu lateral | `UsuarioControllerTest`, `shell.spec` |
| RF48 | Tela de Configurações | ✅ | `/aluno/configuracoes`, `/professor/configuracoes` | `configuracoes.spec` |
| RF57 | Editar nome completo e instituição | ✅ (sem instituição) | `PUT /api/usuarios/eu/nome` · Configurações | `UsuarioTest`, `UsuarioControllerTest`, `configuracoes.spec`, `auth-service.spec` |
| RF58 | Foto de perfil | ✅ | `PUT`/`DELETE /api/arquivos/fotos-de-perfil/eu` · Configurações | `FotoDePerfilControllerTest`, `FotoDePerfilServiceTest`, `avatar.spec` |
| RF59 | Alterar senha confirmando a atual | ✅ | `PUT /api/usuarios/eu/senha` · Configurações | `UsuarioControllerTest`, `UsuarioServiceTest`, `configuracoes.spec` |
| RF60 | E-mail institucional só leitura | ✅ | Configurações; nenhuma rota troca o e-mail | `UsuarioControllerTest` (e-mail no corpo ignorado), `UsuarioTest` |

RF57: só alunos da UFPR usam a plataforma, então **não há campo de instituição**
(decisão de 24/10/2026). Pelo mesmo motivo, a afiliação do artigo é fixa,
"Universidade Federal do Paraná".

#### Trilha, fases e gamificação

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF06 | Barra de progresso para o próximo nível | ✅ | `GET /api/gamificacao/conquistas` · menu lateral, `/aluno/conquistas` | `ConquistasControllerTest`, `conquistas.spec` |
| RF07 | Medalhas e emblemas conquistados | ✅ | `GET /api/gamificacao/conquistas` · `/aluno/conquistas` | `ConcessaoDeEmblemaServiceTest`, `conquistas.spec` |
| RF08 | Nível sobe sozinho ao atingir o XP | ✅ | `TabelaDeNiveis`, `Pontuacao` (níveis em `gam_nivel`) | `TabelaDeNiveisTest`, `PontuacaoTest` |
| RF09 | Trilha com as fases e o estado de cada uma | ✅ | `GET /api/jornada` · `/aluno/dashboard` | `JornadaControllerTest`, `dashboard.spec` |
| RF10 | Progresso percentual na fase ativa | ✅ | `GET /api/jornada/fases/{faseId}` · barra na introdução da fase | — |
| RF11 | Botão "Continuar" no dashboard | ✅ | `faseAtualId` de `GET /api/jornada` · `/aluno/dashboard` | `SequenciaDeFasesTest`, `dashboard.spec` |
| RF12 | Fases desbloqueadas em sequência | ✅ | `GET /api/jornada`, `GET /api/jornada/fases/{faseId}` (409 `FASE_BLOQUEADA`) | `DesbloqueioDeFasesTest`, `JornadaServiceTest` |
| RF13 | Introdução da fase com descrição, tempo estimado e recompensas | ✅ | `GET /api/jornada/fases/{faseId}`, `GET /api/gamificacao/fases/{faseId}/beneficios` · `/aluno/fases/:faseId`; orientação do professor em `/api/professor/fases/{faseId}/orientacao` | `OrientacaoTest`, `fase-introducao.spec` |
| RF14 | XP ao concluir a fase | ✅ | `OuvinteDeFaseConcluida` (reage a `FaseConcluidaEvent`) | `OuvinteDeFaseConcluidaTest`, `ConcessaoDeXpServiceTest` |
| RF15 | Stepper Assistir à missão → Escrever → Receber Feedback | ✅ | `jc-stepper`, `passos-da-fase.ts`; com a missão desligada (`MISSAO_HABILITADA`, JC0128) o stepper tem só Escrever → Receber Feedback | `passos-da-fase.spec`, `fase-introducao.spec`, `missao.spec` |
| RF33 | XP ao concluir etapas e fases | ✅ | `OuvinteDeSubmissaoAprovada`, `OuvinteDeFaseConcluida` | `ConcessaoDeXpServiceTest` |
| RF34 | Emblema ao concluir as etapas obrigatórias da fase | ✅ | `ConcessaoDeEmblemaService` | `ConcessaoDeEmblemaServiceTest` |
| RF35 | Tela de Conquistas com obtidas e bloqueadas | ✅ | `/aluno/conquistas` | `conquistas.spec` |
| RF36 | Aviso ao subir de nível | ✅ | sino (`NIVEL_ALCANCADO`) e pop-up `jc-celebracao-de-nivel` | `OuvinteDeSubidaDeNivelTest`, `celebracao-de-nivel.spec`, `shell.spec` |
| RF49 | Revisitar fase concluída sem perder progresso | ✅ | `/aluno/fases/:faseId` com aviso de revisita | `passos-da-fase.spec`, `fase-introducao.spec` |

#### Missão (vídeo narrativo, ADR-017)

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF16 | Jogo do RPG Paper Maker embutido | ⛔ | Substituído pelo RF91: o jogo virou o vídeo narrativo (ADR-017, JC0131) | Issue JC0036 (#47), substituída pela JC0131 |
| RF17 | Carregamento enquanto a missão inicia | ✅ | Aplicado ao vídeo: a tela mostra o carregamento da fase, e o player, "Carregando o vídeo…" quando os dados não chegam (`jc-player-da-missao`, JC0132) | `missao.spec`, `player-da-missao.spec` |
| RF18 | Registrar as escolhas feitas na missão | ⛔ | Substituído pelo RF91: um vídeo não tem escolhas para registrar (ADR-017) | Issue JC0072 (#83), substituída pela JC0131 |
| RF19 | Instruções na missão (era "painel lateral") | ✅ | Linha "O vídeo é opcional" na barra de baixo da missão; o painel ao lado saiu para o vídeo ocupar a largura (ADR-017, emenda da JC0132) | `missao.spec` |

#### Produção escrita e avaliação

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF20 | Tarefa de escrita com enunciado da fase | ✅ | `/aluno/fases/:faseId/etapas/:etapaId/escrita` (enunciado da etapa, em banco) | `tarefa-escrita.spec` |
| RF21 | Campo com contador de caracteres e limite | ✅ | `jc-editor-rico`, `jc-campo-texto`; limites da etapa validados em `SubmissaoService` | `SubmissaoServiceTest`, `ConteudoRicoTest`, `editor-rico.spec` |
| RF22 | Dicas expansíveis durante a escrita | ✅ | `jc-dicas-etapa` (texto da etapa, em banco); o professor edita em `PUT /api/professor/fases/{faseId}/dicas` (JC0134) | `dicas-etapa.spec`, `ProfessorDicasDaFaseControllerTest` |
| RF23 | Voltar à introdução antes de enviar | ✅ | "Voltar à orientação" na escrita, nos PDFs e na edição final | — |
| RF24 | Enviar a produção para avaliação | ✅ | `POST /api/jornada/etapas/{etapaId}/submissoes` (sempre uma versão nova) | `SubmissaoServiceTest`, `ProgressoEtapaTest` |
| RF25 | Sub-etapas em sequência quando a fase tem várias produções | ✅ | `GET /api/jornada/fases/{faseId}` (409 `ETAPA_BLOQUEADA` no envio) | `SequenciaDeEtapasTest` |
| RF26 | Professor vê as submissões dos alunos | ✅ | `GET /api/avaliacao/pendentes`, `GET /api/avaliacao/avaliadas` · `/professor/avaliacoes` | `AvaliacaoServiceTest`, `AvaliacaoControllerTest`, `fila-avaliacao.spec` |
| RF27 | Avaliar como Aprovada ou Revisão Necessária | ✅ | `POST /api/avaliacao/submissoes/{submissaoId}/feedback` · `/professor/avaliacoes/:submissaoId` | `FeedbackServiceTest`, `avaliar-submissao.spec` |
| RF28 | Texto de feedback do professor | ✅ | mesmo endpoint; comentário obrigatório na revisão | `FeedbackTest`, `FeedbackServiceTest` |
| RF29 | Avisar o aluno quando a entrega for avaliada | ✅ | sino (`OuvinteDeSubmissaoAvaliada`) | `OuvinteDeSubmissaoAvaliadaTest` |
| RF30 | Aprovação: confirmação, texto enviado e XP ganho | ✅ | `/aluno/fases/:faseId/etapas/:etapaId/resultado` | — |
| RF31 | Revisão: texto enviado e feedback do professor | ✅ | mesma tela | `conversa-etapa.spec` |
| RF32 | Revisão: opções de rever a introdução ou tentar de novo | ✅ | mesma tela | — |

#### Biblioteca

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF37 | Professor envia materiais (PDF, vídeo, planilha) | ✅ | `POST /api/biblioteca/materiais` · `/professor/biblioteca` | `MaterialServiceTest`, `BibliotecaControllerTest` |
| RF38 | Organizar por categoria ou fase | ✅ | campos do material; `GET /api/biblioteca/opcoes` | `MaterialServiceTest` |
| RF39 | Excluir ou substituir material | ✅ | `DELETE /api/biblioteca/materiais/{id}`, `PUT .../{id}/arquivo` | `MaterialServiceTest`, `BibliotecaControllerTest` |
| RF40 | Aluno vê a lista de materiais | ✅ | `GET /api/biblioteca/materiais` · `/aluno/biblioteca` | `biblioteca.spec` |
| RF41 | Aluno baixa o material | ✅ | `GET /api/biblioteca/materiais/{id}/download` | `BibliotecaControllerTest`, `biblioteca-service.spec` |
| RF50 | Busca por nome ou descrição | ✅ | parâmetro `termo` de `GET /api/biblioteca/materiais` | `MaterialServiceTest`, `biblioteca.spec` |
| RF51 | Materiais recomendados pela fase atual | ✅ | `GET /api/biblioteca/materiais/recomendados` | `MaterialServiceTest` |
| RF52 | Ver vídeo na plataforma, sem baixar | ✅ | `GET /api/biblioteca/materiais/{id}/reproducao` | `BibliotecaControllerTest` |
| RF53 | Material Visível ou Oculto | ✅ | `PUT /api/biblioteca/materiais/{id}/visibilidade` | `MaterialTest`, `MaterialServiceTest` |
| RF54 | Painel de estatísticas da biblioteca | ✅ | `GET /api/biblioteca/estatisticas` | `MaterialServiceTest` |
| RF55 | Contagem de downloads e visualizações | ✅ | contadores do material, somados no download e na reprodução | `MaterialTest`, `MaterialServiceTest` |
| RF56 | Editar título, fase e tipo do material | ✅ | `PUT /api/biblioteca/materiais/{id}` | `MaterialServiceTest` |

#### Comunidade

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF42 | Criar postagem com título, fase e conteúdo | ✅ | `POST /api/comunidade/postagens` · `/{papel}/comunidade/nova` | `PostagemServiceTest`, `nova-postagem.spec` |
| RF43 | Postagens em ordem cronológica decrescente | ✅ | `GET /api/comunidade/postagens` | `PostagemServiceTest`, `comunidade.spec` |
| RF44 | Ver a postagem completa | ✅ | `GET /api/comunidade/postagens/{id}` | `ComunidadeControllerTest`, `postagem.spec` |
| RF45 | Comentar em postagens | ✅ | `POST`/`GET /api/comunidade/postagens/{id}/comentarios` | `ComentarioServiceTest`, `comentarios-da-postagem.spec` |
| RF46 | Autor exclui a própria postagem ou comentário | ✅ | `DELETE /api/comunidade/postagens/{id}`, `DELETE /api/comunidade/comentarios/{id}` | `PostagemTest`, `ComentarioTest` |
| RF47 | Professor exclui qualquer postagem ou comentário | ✅ | mesmas rotas | `PostagemTest`, `ComentarioTest`, `ComunidadeControllerTest` |
| RF61 | Professor fixa postagens no topo | ✅ | `PUT /api/comunidade/postagens/{id}/fixacao` | `PostagemServiceTest` |
| RF62 | Editor com negrito, itálico, lista e link | ✅ | `jc-editor-rico` em `modo="postagem"` | — |
| RF63 | Postagem com até 5.000 palavras e contador | ✅ | `ConteudoDaPostagem` · contador de palavras | `ConteudoDaPostagemTest`, `contar-palavras.spec` |
| RF64 | Comentário com até 500 caracteres e contador | ✅ | `Comentario` · contador na tela | `ComentarioTest` |
| RF65 | Tempo relativo de publicação ("Há 1 hora") | ✅ | `tempo-decorrido.ts` | `tempo-decorrido.spec` |

### 1.2 Requisitos pedidos pelos professores (RF75–RF91)

O texto completo de cada um está na Parte 4.

| RF | Requisito (resumo) | Situação | Código | Testes |
|---|---|---|---|---|
| RF75 | Matricular alunos sem turma a partir de uma lista | ✅ | `GET /api/professor/turmas/alunos-sem-turma`, `POST .../{turmaId}/matriculas` | `MatriculaServiceTest`, `turmas.spec` |
| RF76 | Professor cadastra benefícios por fase | ✅ | `/api/professor/beneficios` · `/professor/beneficios` | `BeneficioServiceTest`, `ProfessorBeneficioControllerTest`, `beneficios.spec` |
| RF77 | Benefícios concedidos ao concluir a fase | ✅ | `OuvinteDeFaseConcluida`; `GET /api/gamificacao/fases/{faseId}/beneficios` | `ConcessaoDeBeneficioServiceTest`, `BeneficiosDoAlunoServiceTest` |
| RF78 | Professor registra o uso do benefício | ✅ | `POST`/`DELETE /api/professor/beneficios/{id}/concessoes/{concessaoId}/uso` | `UsoDeBeneficioServiceTest` |
| RF79 | Central de notificações | ✅ | `/api/notificacoes` · sino e `/{papel}/notificacoes` | `NotificacaoServiceTest`, `NotificacaoControllerTest`, `sino.spec` |
| RF80 | Aviso ao professor quando o aluno envia | ✅ | `SubmissaoRegistradaEvent` → `ENTREGA_RECEBIDA` | `OuvinteDeSubmissaoRegistradaTest` |
| RF81 | Aviso ao aluno quando é matriculado | ✅ | `MatriculaRealizadaEvent` → `MATRICULA_REALIZADA` | `OuvinteDeMatriculaRealizadaTest` |
| RF82 | Aviso ao aluno quando ganha um benefício | ✅ | `BeneficioConcedidoEvent` → `BENEFICIO_CONCEDIDO` | `OuvinteDeBeneficioConcedidoTest` |
| RF83 | WhatsApp do professor | ✅ | `GET`/`PUT`/`DELETE /api/usuarios/eu/whatsapp` | `TelefoneWhatsappTest`, `whatsapp-do-professor.spec` |
| RF84 | Resgate de benefício pelo WhatsApp | ✅ | `/api/professor/beneficios/{id}/resgate-por-whatsapp`; `linkWhatsapp` em Conquistas | `LinkWhatsappTest`, `BeneficioServiceTest` |
| RF85 | Resumo e Conclusão na Fase 5 | ✅ | etapas no catálogo (`SeedCatalogoLocal`) | `SeedCatalogoLocalTest` |
| RF86 | Edição final do artigo por seção | ✅ | `GET /api/artigo/edicao-final` · `/aluno/fases/:faseId/etapas/:etapaId/edicao-final`; preview em `/aluno/artigo/preview`, com o botão **Exportar para o Overleaf (.zip)** na Fase 5 (`GET /api/artigo/exportacao`, JC0126) | `EdicaoFinalServiceTest`, `MontagemArtigoServiceTest`, `ConteudoArtigoFinalTest`, `ExportacaoArtigoServiceTest`, `edicao-final.spec`, `preview-artigo.spec` |
| RF87 | Turmas, matrícula e vínculo professor-aluno | ✅ | `/api/professor/turmas`, `GET /api/aluno/turmas` · `/professor/turmas`, `/aluno/turma` | `MatriculaServiceTest`, `TurmaControllerTest`, `TurmaSemDependenciasTest`, `turmas.spec` |
| RF88 | Envio de 3 a 5 PDFs de artigos de referência (Fase 2) | ✅ | `POST /api/jornada/etapas/{etapaId}/arquivos`, `POST .../submissoes/arquivos` · `/aluno/fases/:faseId/etapas/:etapaId/arquivos` | `SubmissaoServiceTest`, `ArquivoServiceTest`, `tarefa-arquivos.spec` |
| RF89 | Frase da jornada: um trecho por fase, cadastrado pelo professor | ✅ | `/api/professor/frase`, `GET /api/gamificacao/frase` · faixa no dashboard, cartão em `/professor/orientacoes`, frase na conclusão da jornada | `TrechoDaFraseTest`, `FraseDaJornadaServiceTest`, `FraseDaJornadaControllerTest` |
| RF90 | Nomes editáveis: fase, etapas e medalha | ✅ | `PUT /api/professor/fases/{faseId}/nomes`, `GET`/`PUT /api/professor/emblemas` · cartão "Nomes desta fase" em `/professor/orientacoes` | `FaseTest`, `EtapaTest`, `EmblemaTest`, `CatalogoDeFasesServiceTest`, `CatalogoDeEmblemasServiceTest`, `ProfessorNomesDaFaseControllerTest`, `ProfessorEmblemaControllerTest` |
| RF91 | Trecho do vídeo narrativo no começo de cada fase | ✅ | `/aluno/fases/:faseId/missao` com o `jc-player-da-missao` (controles do sistema, legenda gravada na imagem); vídeos em `frontend/public/videos/`, pela ordem da fase (ADR-017, JC0131 e JC0132) | `missao.spec`, `player-da-missao.spec`, `video-da-missao.spec`, `passos-da-fase.spec`, `fase-introducao.spec` |

### 1.3 Requisitos não funcionais (RNF01–RNF16)

| RNF | Requisito (resumo) | Situação | Evidência |
|---|---|---|---|
| RNF01 | Padrão visual consistente | ✅ | `design.md`, ADR-008, componentes em `compartilhado/` e tokens em `_tokens.scss` |
| RNF02 | Indicadores de progresso no fluxo | ✅ | stepper, barra de XP, barra da fase (RF06, RF10, RF15) |
| RNF03 | Mensagens claras e orientadas à ação | ✅ | textos das telas e dos avisos; erros em `ProblemDetail` com `detail` legível |
| RNF04 | Missão começa em até 5 s | ✅ | vídeo da fase (ADR-017): do clique no play ao vídeo tocando, 0,64 s na Fase 1, em rede limitada (10 Mbps, 40 ms) e sem cache, com o `ng serve`. Os trechos têm 720p, de 0,8 a 1,5 Mbps, e `faststart` (JC0132) |
| RNF05 | Transições em até 2 s | ✅ | medido no build de produção, rede local e limitada (10 Mbps, 40 ms): pior caso 1,1 s na primeira carga sem cache; dentro do app até 350 ms. `relatorio-de-testes.md` §7.2. Issue JC0047 (#58) |
| RNF06 | Upload de até 50 MB | ✅ | `spring.servlet.multipart` (50 MB por arquivo) |
| RNF07 | Senha com hash seguro | ✅ | BCrypt (`PasswordEncoder`); `UsuarioServiceTest` |
| RNF08 | Acesso só autenticado, com JWT | ✅ | `SecurityConfig`, `JwtAuthenticationFilter`; `JwtServiceTest`, testes 401 dos controllers |
| RNF09 | Só HTTPS | ⏳ | depende do ambiente implantado. Issue JC0048 (#59) |
| RNF10 | Área do professor restrita por perfil | ✅ | `@PreAuthorize` por papel em todo endpoint; guard de rota no Angular; testes 403 dos controllers |
| RNF11 | Navegadores modernos | ✅ | 9 fluxos (cadastro, login, navegação, tema, editor, upload, download, exportação e avaliação) em Chrome 157, Edge 157, Firefox 159 e WebKit 27.2 (motor do Safari), todos aprovados; falta conferir no Safari de um Mac. `relatorio-de-testes.md` §7.3. Issue JC0045 (#56) |
| RNF12 | Telas a partir de 1280 px | ✅ | 74 telas em 1280, 1366, 1440 e 1920 px, temas escuro e claro, sem rolagem horizontal. `relatorio-de-testes.md` §7.1. Issue JC0046 (#57, PR #237) |
| RNF13 | Código organizado em camadas | ✅ | monólito modular, ADR-007; `TurmaSemDependenciasTest` |
| RNF14 | Conteúdo das fases configurável sem código | ✅ | fases, etapas, enunciados, dicas, limites e XP em banco (`jrn_fase`, `jrn_etapa`) |
| RNF15 | Disponibilidade de 95% | ⏳ | depende do ambiente implantado. Issue JC0050 (#61) |
| RNF16 | 100 usuários simultâneos | ⏳ | sem teste de carga. Issue JC0049 (#60) |

### 1.4 Resumo

| Grupo | Total | ✅ | 🟡 | ⏳ | ⛔ |
|---|---|---|---|---|---|
| RF01–RF65 (especificação) | 65 | 62 | 0 | 0 | 3 |
| RF75–RF91 (professores) | 17 | 17 | 0 | 0 | 0 |
| RNF01–RNF16 | 16 | 13 | 0 | 3 | 0 |

Não há ⏳ de RF. Os ⛔ são a recuperação de senha por e-mail (RF03), fora do escopo da
entrega (seção 1.5), e o jogo (RF16, RF18), substituído pelo vídeo narrativo (RF91,
ADR-017). Não há 🟡: o RF17, o RF19 e o RF91 fecharam com a entrada dos vídeos (JC0132).
Os ⏳ de RNF dependem de um ambiente implantado.

### 1.5 Fora do escopo da entrega

**RF03 — Recuperação de senha por e-mail.** Decidido em 03/11/2026 (issues JC0062 #73 e
JC0042 #53 fechadas).

- **Por que ficou de fora:** enviar e-mail exige um servidor SMTP, uma dependência nova
  (`spring-boot-starter-mail`) e um ambiente implantado de onde o e-mail saia. O ambiente
  de implantação ainda não está definido (`manual-de-implantacao.md`, seção 7).
- **O que existe hoje:**
  - o usuário autenticado troca a própria senha confirmando a atual (RF59);
  - quem esqueceu a senha recorre a quem administra o sistema, que a redefine direto no
    banco (`manual-de-implantacao.md`, seção 8.1).
- **Trabalho futuro, sem depender de e-mail:** o professor gera, na tela de Turmas, um
  link de redefinição para um aluno da turma dele.
  - O link vale uma vez só e por tempo limitado.
  - O professor entrega o link pelo canal que a turma já usa, como o WhatsApp.
  - O aluno escolhe a senha nova numa tela pública; o professor não vê a senha.
  - Mantém os critérios do link da JC0062: validade, uso único e senha nova guardada
    com BCrypt. Muda o canal de entrega, e quem pede é o professor, não o aluno.
  - Não cria dependência nova entre módulos, porque `turma` já chama a `IdentidadeFacade`.
  - Precisa de uma tabela de tokens no módulo `identidade`.

---
## Parte 2 — Capacidades implementadas sem número na especificação

Tudo abaixo tem código funcionando e testado, mas nenhum texto da v1.1 descreve. Os
números são só identificadores para a conversa com a orientadora.

> ⚠️ Itens marcados **PROPOSTO — confirmar com a orientadora**. Podem virar RF novo,
> ou ser classificados como RNF ou regra de domínio.
>
> Em 24/10/2026 saíram desta parte os itens cujo texto bate com a v1.1: RF66 virou
> **RF01**, RF67 virou **RF02**, RF68 virou **RF05** e RF71 virou **RF26**.

### RF69 — Histórico versionado das submissões da etapa, com o valor do momento
**PROPOSTO — confirmar com a orientadora**

Lista todas as versões que o aluno enviou numa etapa, da mais recente para a mais
antiga, com o feedback de cada uma, e marca qual delas é o **valor do momento** (regra 4
do `CLAUDE.md`: a mais recente aprovada; se nenhuma foi aprovada, a mais recente
enviada). O cálculo mora em um único método de domínio, `SubmissaoService.valorDoMomento`.

- Módulo: `submissao` · Rota: `GET /api/jornada/etapas/{etapaId}/submissoes`
- Telas: `/aluno/fases/:faseId/etapas/:etapaId/historico` e o componente de conversa
  embutido na tela de escrita
- Não é o RF25: na v1.1 o RF25 é a organização em sub-etapas sequenciais (ver a matriz).
  O RF31 cobre só *mostrar* o texto enviado com o feedback; o histórico de todas as
  versões e o valor do momento (regra 4) não têm texto na v1.1.

### RF70 — Reabertura de etapa já aprovada, exigindo nova aprovação
**PROPOSTO — confirmar com a orientadora**

Item aprovado continua editável: ao submeter nova versão de uma etapa `APROVADA`, ela
volta para `EM_ANALISE` e precisa de novo parecer do professor. O XP já concedido não é
removido, e reaprovar não credita XP de novo.

- Módulo: `jornada` (máquina de estados em `ProgressoEtapa`), `submissao` (gatilho)
- Rotas: `POST /api/jornada/etapas/{etapaId}/submissoes` e `.../submissoes/arquivos`
- **Confirma a suspeita.** É a regra 3 da seção 2 e a transição que a seção 10 do
  `CLAUDE.md` chama de *"a que mais gente esquece"*. Tem teste em `ProgressoEtapaTest`,
  mas nenhum código RF em lugar algum.

### RF72 — Exclusão de anexo da orientação pelo professor
**PROPOSTO — confirmar com a orientadora**

O professor remove um anexo da orientação de uma fase. Apaga de verdade — tira o
vínculo, remove o metadado e apaga o conteúdo do disco. A tela confirma antes de chamar.

- Módulo: `jornada`, `arquivo`
- Rota: `DELETE /api/professor/fases/{faseId}/orientacao/anexos/{arquivoId}`
- **Ressalva:** o Javadoc marca RF13, que trata da orientação da fase. Se a
  especificação original não previa excluir anexo, esta é uma capacidade a mais sob um
  código emprestado. Note que `ArquivoService.remover` recusa apagar arquivo citado em
  alguma submissão — a exclusão vale só para material do professor, nunca para produção
  do aluno.

### RF73 — XP não é creditado duas vezes pela mesma conquista
**PROPOSTO — confirmar com a orientadora**

`CreditoXp` é um livro-razão: uma linha por crédito, com `UNIQUE (jornada_id, origem,
origem_id)`. É essa restrição que garante que reaprovar uma etapa (ver RF70) não credite
XP de novo — a garantia fica do lado de quem concede, e não na confiança de que o evento
só será publicado uma vez.

- Módulo: `gamificacao` · Migration `V11` · Sem rota (reage a evento)
- RF14 e RF33 cobrem *conceder* XP; a idempotência não tem código.
- **Possível RNF.** É decisão do ADR-005, e a alternativa descartada está registrada lá.

### RF74 — Arquivo de produção do aluno só é baixado por quem tem direito
**PROPOSTO — confirmar com a orientadora**

O mesmo endpoint de download serve anexo de orientação (material de curso, qualquer
autenticado baixa) e produção privada do aluno. `ArquivoService.podeSerBaixadoPor` é o
ponto único que decide: sem ele, um aluno baixaria o PDF de outro só trocando o UUID da
URL.

- Módulo: `arquivo` · Rota: `GET /api/arquivos/{arquivoId}`
- O Javadoc marca RF13/RF88, que descrevem *baixar*, não *quem pode baixar*.
- **Possível RNF.** É a regra 6 da seção 2 aplicada a um caso concreto.

---

---

## Parte 3 — Citações de RF corrigidas (24/10/2026)

O código citava alguns números de RF que, na v1.1, querem dizer outra coisa. As
citações foram corrigidas no Javadoc e nos comentários; nenhum comportamento mudou.

| Onde | Citava | Na v1.1 esse número é | Passou a citar |
|---|---|---|---|
| Turma e matrícula (`turma`, telas de turma) | RF03 | Recuperação de senha por e-mail | **RF87** (Parte 4) |
| PDFs de referência da Fase 2 | RF20 | Tarefa prática de escrita | **RF88** (Parte 4) |
| Orientação do professor | RF10, RF13 | RF10 é o progresso percentual da fase | **RF13**; RF10 foi para a barra de progresso da introdução |
| XP da aprovação de etapa | RF14 | XP ao concluir a fase | **RF33** |
| XP da conclusão de fase | RF33 | XP de etapas e fases | **RF14, RF33** |
| Login, cadastro, sair, `/eu` | "sem código de RF", RF66–RF68 | — | **RF02, RF01, RF04, RF05** |
| Endpoints da Biblioteca | só RF37/RF38 | — | **RF39–RF41, RF50–RF56**, um por endpoint |

---

## Parte 4 — Requisitos novos vindos da orientação

Pedidos feitos pelos professores nas reuniões de orientação. Diferente da Parte 2, estes
**não precisam de confirmação**. A situação de cada um está na tabela 1.2; cada um
aponta para a issue que o implementou.

### RF75 — Matrícula de alunos sem turma a partir de uma lista
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0077

O professor deve visualizar os alunos cadastrados sem turma e matriculá-los na turma
selecionada, sem precisar saber o e-mail do aluno. "Sem turma" é não ter matrícula
ATIVA, o que inclui quem já foi desmatriculado.

- Módulo: `turma` (lista de alunos via `IdentidadeFacade`)
- Substitui a matrícula por e-mail em `/professor/turmas`

### RF76 — Cadastro de benefícios por fase pelo professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0080

O professor cadastra benefícios (título, descrição e anexo opcional) que os alunos dele
ganham ao concluir uma fase. O benefício pertence ao professor e vale para todas as
turmas dele. O professor pode desativar e reativar (decisão de 28/09/2026). Depois da
primeira concessão (JC0081), não pode mais ser editado nem apagado, só desativado.

- Módulo: `gamificacao` (ADR-009), tabela `gam_beneficio` · Rotas em
  `/api/professor/beneficios` (listar, criar, editar, desativar, reativar, excluir, anexo)
  · Tela `/professor/beneficios`
- Anexo PDF, PNG ou JPEG, com origem `ANEXO_BENEFICIO` no módulo `arquivo`
- No código o nome é **Benefício**, porque "Recompensa" no glossário já é XP, emblema e nível

### RF77 — Concessão de benefícios ao concluir a fase
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0081

Ao concluir uma fase pela primeira vez, o aluno recebe os benefícios ativos do professor
dele para aquela fase. Não é retroativo: vale a data da primeira conclusão. O benefício
não é retirado se a fase for reaberta (mesma lógica da regra 3 para o XP). A introdução
da fase mostra os benefícios disponíveis, o que complementa o RF13.

- Módulo: `gamificacao`, escutando `FaseConcluidaEvent`; tabela `gam_beneficio_concedido`.
  A primeira conclusão é a que gera o crédito de XP da fase (ADR-009 §5a)
- Rotas: `GET /api/gamificacao/fases/{faseId}/beneficios` (introdução da fase) e o campo
  `beneficios` de `GET /api/gamificacao/conquistas`
- Benefício já concedido só pode ser desativado (409 ao editar, apagar ou trocar o anexo)

### RF78 — Registro de uso do benefício pelo professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0082

O professor dono do benefício marca que o aluno já o utilizou. A marcação pode ser
desfeita, e o desfazer também fica registrado.

- Módulo: `gamificacao`; estado em `gam_beneficio_concedido`, histórico em
  `gam_uso_de_beneficio` (ADR-009 §5b)
- Rotas: `GET /api/professor/beneficios/{id}/concessoes` e `POST`/`DELETE`
  `/api/professor/beneficios/{id}/concessoes/{concessaoId}/uso`
- Só o dono do benefício que ainda ensina o aluno marca (403 caso contrário)

### RF79 — Central de notificações dentro do sistema
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0043

Aluno e professor têm um sino com contador de não lidas, um painel com as mais recentes
e a página `/notificacoes` com a lista completa. Clicar numa notificação marca como lida
e leva ao destino. Só dentro do sistema, sem e-mail. É o canal que atende o RF29
(aviso de avaliação) e, com a JC0086, o RF36 (subida de nível).

- Módulo: `notificacao` (ADR-010), que só escuta eventos · Rotas: `GET /api/notificacoes`,
  `GET /api/notificacoes/nao-lidas`, `POST /api/notificacoes/{id}/lida`,
  `POST /api/notificacoes/lidas`

### RF80 — Aviso ao professor quando o aluno envia uma entrega
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0083

Toda submissão, em qualquer versão, notifica o professor da turma ativa do aluno.

- Módulos: `submissao` publica `SubmissaoRegistradaEvent`; `notificacao` grava o aviso
  `ENTREGA_RECEBIDA` ("{Aluno} enviou a versão {N} de {etapa}."), com link para
  `/professor/avaliacoes/{submissaoId}`. O professor vem de `TurmaFacade.professorDoAluno`.

### RF81 — Aviso ao aluno quando é matriculado numa turma
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0084

Matrícula e rematrícula notificam o aluno de que a jornada está liberada.

- Módulos: `turma` publica `MatriculaRealizadaEvent`; `notificacao` grava o aviso
  `MATRICULA_REALIZADA` ("Sua matrícula na turma {código} está ativa. Sua jornada já está
  liberada."), com link para `/aluno/dashboard`. A origem é o `eventoId`, para a
  rematrícula gerar aviso novo (ADR-010 §7).

### RF82 — Aviso ao aluno quando ganha um benefício
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0085

Cada benefício concedido (RF77) gera uma notificação para o aluno.

- Módulos: `gamificacao` publica `BeneficioConcedidoEvent` a cada concessão; `notificacao`
  grava o aviso `BENEFICIO_CONCEDIDO` ("Benefício conquistado: {título}" / "Você ganhou
  este benefício ao concluir a fase {fase}. Veja como usar em Conquistas."), com link para
  `/aluno/conquistas`. A origem é a concessão, única por aluno e benefício.

### RF83 — Telefone de WhatsApp do professor
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0087

O professor pode cadastrar, alterar e remover um número de WhatsApp no perfil. É
opcional e só chega ao aluno dentro do link de um benefício que ele ganhou (RF84).

- Módulo: `identidade`; coluna `idt_usuario.telefone_whatsapp` (V30), só dígitos com o 55
- Só números do Brasil (decisão de 28/09/2026): DDD sem zero, 8 ou 9 dígitos, celular
  com 9 na frente (`TelefoneWhatsapp`)
- Rotas: `GET`/`PUT`/`DELETE /api/usuarios/eu/whatsapp`, só PROFESSOR. O telefone não
  entra no `UsuarioDTO`: outros módulos o pedem por `IdentidadeFacade.obterTelefoneWhatsapp`
- Tela: cartão "WhatsApp" em Configurações, só para professor

### RF84 — Resgate de benefício pelo WhatsApp
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0088

No benefício marcado para resgate pelo WhatsApp, o aluno tem um botão que abre o
WhatsApp do professor com uma mensagem padrão já escrita (link `wa.me`). O sistema
prepara a mensagem; quem envia é o aluno.

- Módulo: `gamificacao` (ADR-009 §5c): coluna `gam_beneficio.resgate_por_whatsapp` (V31),
  link montado por `LinkWhatsapp` com o telefone do dono do benefício
  (`IdentidadeFacade.obterTelefoneWhatsapp`)
- Rotas: `POST`/`DELETE /api/professor/beneficios/{id}/resgate-por-whatsapp` (pode mudar
  sempre; ligar exige telefone) e o campo `linkWhatsapp` em `GET /api/gamificacao/conquistas`
- Tela: caixa "Resgatar pelo WhatsApp" no cartão do benefício (professor) e botão "Agendar
  pelo WhatsApp" em Conquistas (aluno)

### RF85 — Etapas de Resumo e Conclusão na Fase 5
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0039

A Fase 5 tem as etapas "Resumo" (500 a 1.500 caracteres) e "Conclusão" (1.000 a 6.000
caracteres), escritas no editor rico e avaliadas pelo professor como as demais.

- Módulo: `jornada` (catálogo) e `submissao`

### RF86 — Edição final do artigo completo
**Origem:** reunião de orientação de 21/09/2026 · **Issue:** JC0066

O sistema monta o artigo completo a partir do valor do momento de cada seção (Título,
Resumo, Introdução, Fundamentação, Metodologia, Resultados e Conclusão). O aluno ajusta
cada seção e encaminha o resultado final para avaliação. Os ajustes ficam só no artigo
final; as submissões das fases anteriores não mudam.

- Módulo: `artigo` e `submissao` (ADR-014). **Implementado em 24/10/2026** — ver a
  tabela 1.1. A ordem das seções segue a da exportação; a definitiva é dúvida em aberto
  com a orientadora (JC0093).

### RF87 — Turmas, matrícula e vínculo professor-aluno
**Origem:** pedido dos professores · **Numerado em:** 24/10/2026 (o código citava RF03 por engano)

O professor cria turmas e matricula alunos; o aluno sem matrícula ativa não tem jornada.
Cada aluno tem no máximo uma matrícula ativa, e o professor só avalia alunos das turmas
dele (regra 6 do `CLAUDE.md`).

- Módulo: `turma` (ADR-006), que só depende de `identidade`
- Rotas: `/api/professor/turmas` (criar, listar, detalhar, matricular, desmatricular) e
  `GET /api/aluno/turmas` · Telas `/professor/turmas` e `/aluno/turma`

### RF88 — Envio dos PDFs de artigos de referência
**Origem:** pedido dos professores · **Numerado em:** 24/10/2026 (o código citava RF20 por engano) · **Issue:** JC0079

Na Fase 2, o aluno envia de 3 a 5 PDFs de artigos relacionados como uma produção
avaliada pelo professor, versionada como qualquer submissão. Os limites ficam na etapa,
em banco.

- Módulos: `submissao` e `arquivo` (ADR-003)
- Rotas: `POST /api/jornada/etapas/{etapaId}/arquivos` (um arquivo por requisição) e
  `POST /api/jornada/etapas/{etapaId}/submissoes/arquivos` · Tela
  `/aluno/fases/:faseId/etapas/:etapaId/arquivos`

### RF89 — Frase da jornada
**Origem:** orientação de 09/11/2026 · **Numerado em:** 10/11/2026 · **Issue:** JC0129

O professor cadastra um trecho curto (até 40 caracteres) em cada fase. Juntos, na ordem
das fases, os trechos formam uma frase motivacional. O aluno ganha o trecho de uma fase
ao concluí-la e vê, no dashboard, os trechos ganhos e os espaços que faltam; ao concluir a
jornada, vê a frase inteira. A frase é igual para todos os alunos, qualquer professor pode
alterá-la, e o aluno sempre vê o texto atual. Reabrir uma etapa aprovada não tira o
trecho já ganho (regra 3 do `CLAUDE.md`).

- Módulo: `gamificacao` (ADR-016)
- Rotas: `GET /api/professor/frase`, `PUT`/`DELETE /api/professor/frase/fases/{faseId}`
  e `GET /api/gamificacao/frase` · Telas `/aluno/dashboard`, `/professor/orientacoes` e
  a conclusão da jornada em `/aluno/fases/:faseId/etapas/:etapaId/resultado`

### RF90 — Nomes editáveis: fase, etapas e medalha
**Origem:** pedido do professor orientador (reaproveitar o sistema de um ano para o outro) · **Numerado em:** 10/11/2026 · **Issue:** JC0130

O professor muda o nome de cada fase, das etapas dela e da medalha da fase, sem
programador. A trilha é uma só: qualquer professor edita e todos os alunos veem o nome
novo na hora, inclusive quem está no meio da jornada. Os avisos já enviados no sino
continuam com o nome antigo (ADR-010). A imagem da medalha, a descrição, os enunciados e
a quantidade de fases e etapas não mudam por aqui.

- Módulos: `jornada` (fase e etapas) e `gamificacao` (medalha, ADR-005); rotas separadas,
  porque nenhum módulo importa a gamificação
- Rotas: `PUT /api/professor/fases/{faseId}/nomes`, `GET /api/professor/emblemas` e
  `PUT /api/professor/emblemas/fase/{faseOrdem}` · Tela `/professor/orientacoes`

### RF91 — Trecho do vídeo narrativo no começo de cada fase
**Origem:** sugestão dos professores para substituir o jogo, aprovada em 23/11/2026 ·
**Numerado em:** 23/11/2026 · **Issues:** JC0131 (tela) e JC0132 (vídeos)

Antes de produzir, o aluno pode assistir ao trecho da história da jornada que
corresponde à fase: a abdução e a chegada à nave na Fase 1, a biblioteca na Fase 2, o
laboratório e a revisão na Fase 3, o observatório na Fase 4, e a batalha contra Artigon
com a volta à Terra na Fase 5. O vídeo tem narração, legenda em português gravada na
imagem e controles do sistema;
não começa sozinho, e o aluno pode pular para a produção a qualquer momento. Nada é
registrado sobre ter assistido. Substitui o RF16 (jogo embutido) e o RF18 (registrar as
escolhas da missão).

- Sem backend: os trechos são arquivos estáticos do frontend, escolhidos pela ordem da
  fase (ADR-017, exceção registrada ao RNF14)
- Tela `/aluno/fases/:faseId/missao` · vídeos em `frontend/public/videos/`

---

## Como manter este arquivo

1. Endpoint novo que atende requisito leva o código no Javadoc (seção 6 do `CLAUDE.md`)
   **e** atualiza a linha dele na matriz da Parte 1.
2. Antes de citar um número, confira o texto dele em `requisitos-originais-v1.1.md`: o
   número precisa dizer a mesma coisa que o código faz (ver a Parte 3).
3. Requisito novo pedido pelos professores entra na Parte 4 com o próximo número livre
   e ganha linha na tabela 1.2.
4. Item da Parte 2 que a orientadora confirmar vira RF da Parte 4; se ela apontar um RF
   da v1.1, troque o número e mova para a tabela 1.1.
5. Ao mudar a situação de um requisito, atualize também o resumo (1.4).
