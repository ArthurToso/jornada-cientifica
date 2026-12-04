# Histórias de Usuário — Jornada Científica

**Versão:** 03/12/2026

## Como este documento foi escrito

O desenvolvimento foi guiado por issues no GitHub, com o identificador `JCxxxx` e um quadro
Kanban (Backlog → Ready → In progress → In review → Done). A maior parte das issues foi
escrita já no formato de história de usuário, com critérios de aceitação. As primeiras,
do começo do projeto, foram **reconstruídas de forma retroativa** a partir do código e do
histórico do git (`backlog-retroativo.md`).

Este documento junta as histórias que descrevem o que o usuário faz no sistema. Algumas
issues trazem mais de uma história e algumas histórias juntam mais de uma issue. As
issues só técnicas (estrutura do projeto, arquitetura, testes, documentação) ficaram de
fora. Os critérios foram reescritos do ponto de vista de quem usa, sem detalhes de
implementação. O texto completo de cada issue continua no GitHub.

**Situação:**
- ✅ Entregue: atende a todos os critérios.
- 🟡 Parcial: falta parte de um critério, indicada na história.
- ⏳ Pendente: ainda não implementada.
- ⛔ Fora do escopo: deixada de fora da entrega por decisão, com justificativa na história.

| Tema | Histórias | ✅ | 🟡 | ⏳ | ⛔ |
|---|---:|---:|---:|---:|---:|
| 1. Conta e acesso | 6 | 5 | 0 | 0 | 1 |
| 2. Turmas | 3 | 3 | 0 | 0 | 0 |
| 3. Jornada | 7 | 7 | 0 | 0 | 0 |
| 4. Produção e avaliação | 6 | 6 | 0 | 0 | 0 |
| 5. Artigo final | 4 | 4 | 0 | 0 | 0 |
| 6. Gamificação | 6 | 6 | 0 | 0 | 0 |
| 7. Notificações | 3 | 3 | 0 | 0 | 0 |
| 8. Biblioteca | 5 | 5 | 0 | 0 | 0 |
| 9. Comunidade | 4 | 4 | 0 | 0 | 0 |
| 10. Conteúdo da trilha | 3 | 3 | 0 | 0 | 0 |
| **Total** | **47** | **46** | **0** | **0** | **1** |

---

## 1. Conta e acesso

### HU01 — Criar minha conta
**Como** estudante, **quero** criar uma conta com meu e-mail institucional **para** entrar
na plataforma sem depender de cadastro feito por outra pessoa.

- A conta é criada com nome, e-mail institucional e senha, e a pessoa já entra logada.
- O cadastro público cria sempre um aluno, nunca um professor.
- Um e-mail já cadastrado é recusado com mensagem clara.
- A tela de cadastro apresenta as cinco fases antes de a pessoa ter conta.

RF01 · JC0022 (#33) · ✅

### HU02 — Entrar e sair
**Como** aluno ou professor, **quero** entrar com meu e-mail e senha **para** usar só as
funções do meu perfil.

- Login correto abre o painel do papel da pessoa; login errado não entra.
- O aluno não abre telas do professor, nem o professor as do aluno.
- "Sair" encerra a sessão naquele navegador.

RF02, RF04, RF05 · JC0007 (#18) · ✅

### HU03 — Corrigir meu nome
**Como** usuário, **quero** alterar meu nome completo **para** manter meus dados corretos.

- Configurações mostra nome e e-mail; o nome pode ser alterado.
- O e-mail institucional só pode ser lido; uma requisição forjada não o altera.
- O nome novo aparece no menu sem precisar entrar de novo.

RF48, RF57, RF60 · JC0063 (#74) · ✅ (o campo "instituição" foi retirado: a plataforma é só da UFPR)

### HU04 — Trocar minha senha
**Como** usuário logado, **quero** trocar minha senha confirmando a atual **para** manter a
conta segura.

- Pede a senha atual, a nova e a confirmação.
- Se a senha atual estiver errada, nada muda; se der certo, a senha antiga deixa de valer.

RF59 · JC0065 (#76) · ✅

### HU05 — Ter uma foto de perfil
**Como** usuário, **quero** enviar ou trocar minha foto **para** ser reconhecido na plataforma.

- Aceita PNG ou JPEG até 2 MB; a foto anterior é apagada.
- A foto aparece em todos os avatares (menu, conversa da etapa, turmas, comentários).
- Sem foto, aparecem as iniciais.

RF58 · JC0064 (#75) · ✅

### HU06 — Recuperar a senha por e-mail
**Como** usuário que esqueceu a senha, **quero** receber um link de redefinição por e-mail
**para** voltar a acessar a conta.

- A resposta é a mesma exista ou não a conta, para não revelar quem está cadastrado.
- O link vale por tempo limitado e só uma vez.

RF03 · JC0062 (#73) · ⛔ Fora do escopo da entrega (03/11/2026): exige servidor de e-mail e ambiente implantado. Enquanto isso, quem administra redefine a senha pelo banco; a alternativa sem e-mail (link gerado pelo professor) está em `requisitos.md`, seção 1.5

---

## 2. Turmas

### HU07 — Montar minha turma
**Como** professor, **quero** criar turmas e matricular alunos **para** definir por quem sou
responsável na orientação e na avaliação.

- O professor cria e lista as próprias turmas.
- O cartão "Alunos sem turma" lista os alunos cadastrados sem matrícula, com busca, e
  matricula com um clique.
- Um aluno tem no máximo uma matrícula ativa; se dois professores tentam ao mesmo tempo,
  o segundo recebe um aviso claro.
- Desmatricular encerra o vínculo sem apagar o histórico.

RF75, RF87 · JC0030 (#41), JC0032 (#43), JC0077 (#107) · ✅

### HU08 — Saber por que ainda não posso começar
**Como** aluno sem turma, **quero** uma explicação clara da minha situação **para** entender
por que a jornada ainda não abriu.

- O aluno sem matrícula vai para uma tela explicativa, e não para uma tela de erro.
- A tela diz que o professor vai encontrá-lo pelo nome.
- Quando é matriculado, o aluno recebe o aviso no sino (HU35).

RF87 · JC0032 (#43) · ✅

### HU09 — Só meu professor vê meu trabalho
**Como** aluno, **quero** que só o professor da minha turma acesse minhas produções **para**
preservar minha privacidade.

- O professor não vê, na fila nem pelo endereço direto, submissões de alunos de outra turma.
- O professor não baixa PDFs de alunos de outra turma.
- Conhecer o identificador de uma submissão não basta para abri-la.

RF87, regra 6 do CLAUDE.md §2 · JC0031 (#42) · ✅

---

## 3. Jornada

### HU10 — Ver minha trilha e retomar de onde parei
**Como** aluno, **quero** ver as cinco fases com meu progresso e voltar direto à fase em
andamento **para** não precisar procurar onde parei.

- O mapa mostra as fases em ordem, cada uma concluída, em andamento ou bloqueada.
- A fase ativa mostra o percentual e o botão "Continuar", que leva à etapa certa.
- Fase bloqueada não oferece ação.

RF09, RF10, RF11 · JC0010 (#21), JC0074 (#85) · ✅

### HU11 — Desbloquear a próxima fase
**Como** aluno, **quero** que a próxima fase abra sozinha quando eu terminar a anterior
**para** seguir a trilha sem depender de ninguém.

- A Fase 1 já começa aberta.
- A fase seguinte abre quando todas as etapas da anterior foram aprovadas.
- Fase bloqueada não abre nem pelo endereço direto.
- Reenviar uma etapa já aprovada não fecha uma fase que o aluno já tinha alcançado.

RF12 · JC0076 (#98) · ✅

### HU12 — Avançar etapa por etapa
**Como** professor, **quero** que o aluno só comece a etapa seguinte depois da minha
aprovação **para** que ele não construa em cima de uma base que ainda vou pedir para revisar.

- A etapa seguinte abre quando a anterior foi aprovada pelo menos uma vez.
- A etapa bloqueada explica do que depende ("Artigos de Referência em análise").
- Depois de uma aprovação, o aluno recebe uma ação clara para continuar.

RF25 · JC0075 (#86), JC0089 (#119) · ✅

### HU13 — Revisitar uma fase concluída
**Como** aluno, **quero** voltar a uma fase que já concluí **para** consultar a orientação,
as produções e os feedbacks sem perder meu progresso.

- Fases concluídas oferecem "Revisitar".
- Revisitar não muda o estado da fase nem tira XP ou emblemas.
- Uma nova versão enviada durante a revisita segue a regra normal: volta para análise.

RF49 · JC0044 (#55) · ✅

### HU14 — Publicar a orientação da fase
**Como** professor, **quero** publicar um texto e anexos para cada fase **para** contextualizar
o que o aluno vai estudar e produzir.

- O professor publica e revisa o texto da orientação, sem criar duplicatas.
- Pode anexar vários materiais; um anexo novo não substitui os anteriores.
- O aluno vê a orientação e os anexos na introdução da fase.

RF13 · JC0011 (#22), JC0018 (#29) · ✅

### HU15 — Consultar dicas enquanto escrevo
**Como** aluno, **quero** ver dicas da etapa durante a escrita **para** ter orientação sem sair
da tarefa.

- A tela de escrita mostra um bloco de dicas que abre e fecha, quando a etapa tem dicas.
- As dicas vêm do cadastro da etapa, não do código da tela.
- Abrir ou fechar as dicas não mexe no texto.

RF20–RF23 · JC0073 (#84) · ✅

### HU16 — Assistir à missão da fase
**Como** aluno, **quero** assistir ao trecho da história da jornada no começo da fase
**para** entrar na fase pela narrativa antes de escrever.

- O vídeo toca dentro da página, com controles e legenda em português.
- Não começa sozinho, e posso pular para a produção a qualquer momento.
- A missão nunca substitui a avaliação humana da produção.

RF15, RF17, RF19, RF91 · JC0131 (#243), JC0132 · ✅ A tela toca o trecho da fase no player do sistema (ADR-017, emenda da JC0132). O jogo (RF16, RF18) foi substituído pelo vídeo.

---

## 4. Produção e avaliação

### HU17 — Enviar minha produção sem perder versões
**Como** aluno, **quero** enviar a produção de cada etapa e guardar todas as versões **para**
ser avaliado sem perder minha evolução.

- Cada envio cria uma versão nova; nenhuma versão anterior é alterada ou apagada.
- O tamanho mínimo e máximo da etapa é conferido antes do envio.
- O aluno vê o resultado e o histórico de cada etapa.

RF20–RF24, RF69 · JC0012 (#23), JC0019 (#30) · ✅

### HU18 — Escrever com formatação acadêmica
**Como** aluno, **quero** formatar as seções do artigo e citar referências **para** produzir um
texto acadêmico que possa ser exportado depois.

- O editor oferece só a formatação que o artigo final aceita.
- Formatação fora da barra e links inseguros são recusados pelo servidor.
- O contador considera só o texto escrito, não a formatação.
- O aluno cadastra referências, cita no texto e insere figuras com legenda.

RF20, RF21, RF25 · JC0025 (#36), JC0097 (#162) · ✅

### HU19 — Enviar e revisar os artigos de referência
**Como** aluno, **quero** enviar de 3 a 5 PDFs e, na revisão, partir da minha última lista
**para** atender ao professor sem refazer a entrega inteira.

- Só PDFs; o botão "Entregar" só fica ativo com 3 a 5 arquivos.
- Na revisão, a lista já vem com os PDFs da última versão; o aluno tira e acrescenta.
- Os PDFs retirados continuam visíveis na versão anterior do histórico.

RF88 · JC0023 (#34), JC0079 (#109) · ✅

### HU20 — Avaliar a produção do aluno
**Como** professor, **quero** aprovar ou pedir revisão de cada versão **para** orientar o aluno
preservando toda a evolução.

- A fila mostra as submissões pendentes, as mais antigas primeiro, e as já avaliadas.
- Pedir revisão exige um comentário.
- Cada versão recebe um parecer só, e versão superada não é avaliada.
- O estado da etapa acompanha o parecer, e o aluno é avisado no sino.

RF26–RF29 · JC0013 (#24) · ✅

### HU21 — Ver a conversa da etapa
**Como** aluno ou professor, **quero** ver versões e pareceres em sequência, como uma conversa,
**para** entender a evolução da produção.

- Cada versão aparece junto do parecer que recebeu.
- O aluno vê o último feedback antes de enviar uma nova tentativa.
- O professor, ao avaliar, vê o histórico inteiro do aluno naquela etapa.

RF26, RF32 · JC0020 (#31) · ✅

### HU22 — Alterar algo que já foi aprovado
**Como** aluno, **quero** poder mudar uma etapa já aprovada **para** melhorar meu trabalho
quando eu quiser.

- Enviar nova versão de uma etapa aprovada a coloca de novo em análise.
- O XP já ganho não é retirado, e a reaprovação não dá XP de novo.
- Enquanto não houver nova aprovação, o artigo usa a última versão aprovada (o "valor do
  momento").

RF30, RF31 · JC0012 (#23), JC0013 (#24) · ✅

---

## 5. Artigo final

### HU23 — Montar e ajustar o artigo completo
**Como** aluno, **quero** ver meu artigo inteiro montado a partir das fases e ajustar cada seção
**para** entregar uma versão final coesa sem refazer as fases.

- Na primeira abertura, cada seção vem com o valor do momento da etapa de origem.
- "Reimportar" traz de novo o texto da origem, com confirmação.
- Os limites de tamanho valem por seção.
- Os ajustes não alteram as etapas de origem.

RF86 · JC0066 (#77), JC0125 (#219) · ✅

### HU24 — Ver como o artigo está ficando
**Como** aluno, **quero** pré-visualizar o artigo em qualquer fase **para** acompanhar o
resultado no formato acadêmico.

- A pré-visualização mostra o artigo até a fase escolhida, em duas colunas e páginas A4.
- Título, seções, figuras, legendas e referências aparecem quando já existem.

RF86 · JC0094 (#157), JC0095–JC0099 · ✅

### HU25 — Baixar o artigo para o Overleaf
**Como** aluno, **quero** baixar o artigo em LaTeX **para** continuar no Overleaf.

- O botão de exportar fica na pré-visualização do artigo completo (Fase 5).
- O pacote `.zip` traz o `.tex` em LaTeX comum, as figuras e as referências.
- O texto do aluno é convertido de forma segura.
- Uma falha na geração não altera nenhuma produção.

RF86 · JC0068 (#79), JC0126 (#220) · ✅ O padrão SBC ficou de fora por decisão (ADR-001, seção 11)

### HU26 — Concluir a jornada
**Como** aluno, **quero** enviar o artigo final e receber o parecer do professor **para**
concluir formalmente a jornada.

- O professor avalia a edição final no mesmo fluxo das outras etapas, vendo o artigo por seção.
- Revisão gera nova versão, sem apagar a anterior.
- A aprovação conclui a Fase 5 e a jornada, com recompensa concedida uma vez só.
- A tela de resultado anuncia a jornada concluída e leva ao artigo para exportar.

RF86 · JC0069 (#80), JC0127 (#226) · ✅

---

## 6. Gamificação

### HU27 — Acompanhar XP, nível e emblemas
**Como** aluno, **quero** ver meu XP, meu nível e meus emblemas **para** perceber minha evolução.

- Ganho XP na primeira aprovação de cada etapa e ao concluir cada fase.
- O nível sobe sozinho; nome, nível e XP ficam sempre visíveis.
- Conquistas mostra a barra até o próximo nível e os emblemas obtidos e bloqueados.

RF05–RF08, RF14, RF33–RF36 · JC0026 (#37) · ✅

### HU28 — Comemorar a subida de nível
**Como** aluno, **quero** um aviso de celebração quando subo de nível **para** sentir a
conquista na hora.

- O pop-up aparece uma vez, com o nome do novo nível e um botão para Conquistas.
- Fecha com Esc, com clique fora e com "Fechar".
- Com animação reduzida no sistema, nada se mexe.

Sem RF (pedido do autor) · JC0113 (#201) · ✅

### HU29 — Oferecer benefícios por fase
**Como** professor, **quero** cadastrar benefícios que meus alunos ganham ao concluir cada fase
**para** dar à gamificação um incentivo concreto da disciplina.

- O professor cria, edita, desativa e reativa os próprios benefícios, com anexo opcional.
- Não vê os benefícios de outro professor.
- Benefício já concedido não pode ser editado nem apagado; desativar continua permitido.

RF76 · JC0080 (#110) · ✅

### HU30 — Receber benefícios ao concluir a fase
**Como** aluno, **quero** ver o que ganho em cada fase e receber os benefícios ao concluí-la
**para** saber o que conquistei.

- A introdução da fase mostra os benefícios disponíveis.
- Ao concluir a fase pela primeira vez, o aluno recebe os benefícios ativos do professor.
- Conquistas mostra cada benefício como disponível ou utilizado.

RF13, RF77 · JC0081 (#111) · ✅

### HU31 — Controlar o uso dos benefícios
**Como** professor, **quero** marcar que o aluno já usou um benefício **para** controlar o que
foi aplicado sem planilha paralela.

- Por benefício, o professor vê quem recebeu e o estado de cada um.
- Marcar grava a data e quem marcou; desfazer também fica registrado.
- O aluno vê "Utilizado em dd/mm/aaaa".

RF78 · JC0082 (#112) · ✅

### HU32 — Agendar o benefício pelo WhatsApp
**Como** aluno, **quero** um botão que abra o WhatsApp do professor com a mensagem pronta
**para** agendar o benefício sem procurar o contato.

- O professor cadastra o próprio número em Configurações; o campo não aparece para aluno.
- O professor liga o resgate pelo WhatsApp em cada benefício.
- O número só chega ao aluno que ganhou aquele benefício, dentro do link.
- Clicar no botão não marca o benefício como usado.

RF83, RF84 · JC0087 (#117), JC0088 (#118) · ✅

---

## 7. Notificações

### HU33 — Ter um lugar só para os avisos
**Como** aluno ou professor, **quero** um sino com minhas notificações **para** saber o que
mudou sem procurar tela por tela.

- O sino mostra quantas notificações não foram lidas, e o painel traz as 10 mais recentes.
- Clicar numa notificação a marca como lida e leva ao destino; há "Marcar todas".
- O aluno é avisado quando a etapa é aprovada ou precisa de revisão, e quando sobe de nível.
- Um mesmo evento nunca gera duas notificações.

RF29, RF36, RF79 · JC0043 (#54), JC0086 (#116) · ✅

### HU34 — Saber quando há entrega para avaliar
**Como** professor, **quero** ser avisado quando um aluno meu envia uma entrega **para** avaliar
sem conferir a fila o tempo todo.

- Cada envio gera "Ana Souza enviou a versão 2 de Introdução", com link para a avaliação.
- Envio de aluno sem turma não gera aviso.

RF80 · JC0083 (#113) · ✅

### HU35 — Saber da matrícula e dos benefícios
**Como** aluno, **quero** ser avisado quando sou matriculado e quando ganho um benefício
**para** saber que a jornada está liberada e o que ganhei.

- A matrícula gera "Você foi matriculado na turma X", com link para o painel.
- Cada benefício ganho gera um aviso com o título dele, com link para Conquistas.

RF81, RF82 · JC0084 (#114), JC0085 (#115) · ✅

---

## 8. Biblioteca

### HU36 — Publicar e organizar materiais
**Como** professor, **quero** publicar, editar, ocultar e excluir materiais **para** manter um
acervo de apoio organizado.

- O material tem título, descrição, tipo e fase opcional; arquivo de até 50 MB.
- Ocultar tira o material da vista dos alunos sem excluí-lo.
- O arquivo pode ser substituído sem republicar o material.
- Aluno não faz nenhuma operação de gestão.

RF37–RF39, RF53, RF56 · JC0040 (#51), JC0052 (#63), JC0053 (#64) · ✅

### HU37 — Encontrar e baixar materiais
**Como** aluno, **quero** buscar e baixar materiais **para** achar rápido o apoio de que preciso.

- O aluno vê só os materiais visíveis.
- A busca por título ou descrição combina com os filtros de fase e categoria.
- Sem resultado, a tela diz isso claramente.

RF40, RF41, RF50 · JC0054 (#65) · ✅

### HU38 — Receber materiais da minha fase
**Como** aluno, **quero** ver os materiais recomendados para a fase em que estou **para**
priorizar o que é relevante agora.

- A Biblioteca mostra uma seção com os materiais da fase atual.
- Revisitar uma fase antiga não muda a recomendação.

RF51 · JC0055 (#66) · ✅

### HU39 — Assistir vídeos na plataforma
**Como** aluno, **quero** assistir aos vídeos sem baixá-los **para** estudar direto na Biblioteca.

- Material de vídeo abre num player na própria página.
- Assistir conta como visualização nas estatísticas.

RF52 · JC0056 (#67) · ✅

### HU40 — Ver o que os alunos mais usam
**Como** professor, **quero** acompanhar visualizações e downloads **para** saber quais materiais
são mais úteis.

- O painel mostra o total de materiais, a distribuição por fase e o material mais acessado.
- Só contam os acessos de alunos, não os do professor.

RF54, RF55 · JC0057 (#68) · ✅

---

## 9. Comunidade

### HU41 — Publicar e ler discussões
**Como** aluno ou professor, **quero** criar e ler postagens ligadas às fases **para** trocar
dúvidas e experiências.

- A postagem tem título, fase e conteúdo com negrito, itálico, lista e link.
- O limite é de 5.000 palavras, com contador visível.
- A lista é da mais recente para a mais antiga, com autor e tempo decorrido.

RF42–RF44, RF62, RF63 · JC0041 (#52), JC0058 (#69), JC0061 (#72) · ✅

### HU42 — Comentar uma postagem
**Como** aluno ou professor, **quero** comentar uma postagem **para** responder dúvidas.

- O comentário tem até 500 caracteres, com contador.
- Os comentários aparecem do mais antigo para o mais recente, com autor e tempo decorrido.

RF45, RF64, RF65 · JC0059 (#70) · ✅

### HU43 — Excluir e moderar conteúdo
**Como** autor, **quero** excluir o que publiquei; **como** professor, **quero** moderar qualquer
postagem ou comentário **para** manter as discussões adequadas.

- O autor exclui a própria postagem ou o próprio comentário; ninguém mais exclui o de outro.
- O professor exclui qualquer conteúdo.
- Excluir uma postagem exclui os comentários dela.

RF46, RF47 · JC0060 (#71) · ✅

### HU44 — Destacar uma postagem
**Como** professor, **quero** fixar postagens importantes **para** mantê-las no topo do fórum.

- Só o professor fixa e desafixa.
- As fixadas aparecem antes das demais.

RF61 · JC0061 (#72) · ✅

---

## 10. Conteúdo da trilha

As fases, as etapas e as medalhas são as mesmas para todas as turmas. As histórias deste
tema deixam o professor ajustar esse conteúdo sem programador, para reaproveitar o
sistema de um ano para o outro. Vieram depois das outras e por isso ganharam um tema
próprio no fim, em vez de mudar a numeração das anteriores.

### HU45 — Editar as dicas das etapas
**Como** professor, **quero** editar as dicas de cada etapa **para** adaptar a orientação da
escrita à minha turma sem depender de programador.

- O professor vê e edita as dicas de todas as etapas de uma fase, na tela de Orientações.
- Deixar a dica em branco tira o quadro de dicas daquela etapa.
- O aluno vê a dica nova na próxima vez que abrir a etapa.

RF22 · JC0134 (#249) · ✅

### HU46 — Renomear fase, etapas e medalha
**Como** professor, **quero** mudar o nome da fase, das etapas dela e da medalha da fase
**para** reaproveitar a trilha de um ano para o outro.

- Qualquer professor edita, e todos os alunos veem o nome novo na hora, inclusive quem
  está no meio da jornada.
- Os avisos já enviados no sino continuam com o nome antigo.
- A imagem e a descrição da medalha, os enunciados e a quantidade de fases e etapas não
  mudam por aqui.

RF90 · JC0130 (#235) · ✅

### HU47 — Montar a frase da jornada
**Como** professor, **quero** cadastrar um trecho curto em cada fase **para** que, juntos, os
trechos formem uma frase que o aluno completa ao longo da jornada.

- Cada fase tem no máximo um trecho, de até 40 caracteres; qualquer professor altera.
- O aluno ganha o trecho ao concluir a fase e vê, no painel, os trechos ganhos e os espaços
  que faltam; ao concluir a jornada, vê a frase inteira.
- O aluno sempre vê o texto atual, e reabrir uma etapa aprovada não tira o trecho ganho.

RF89 · JC0129 (#233) · ✅

---

## Histórias fora deste documento

- **JC0093 (#155):** dúvidas sobre o conteúdo do artigo final (abstract em inglês, ordem das
  seções). Também espera a orientação.
- **Requisitos não funcionais:** compatibilidade, responsividade, desempenho, HTTPS,
  capacidade e disponibilidade (JC0045–JC0050). Estão no documento de requisitos, não como
  histórias.
