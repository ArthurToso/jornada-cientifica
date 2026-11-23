# Documento de Requisitos — Jornada Científica

Plataforma web gamificada para o ensino de escrita de artigos científicos.
Trabalho de Conclusão de Curso — Tecnologia em Análise e Desenvolvimento de Sistemas, UFPR.

| | |
|---|---|
| **Versão** | 1.0, 27/10/2026 |
| **Base** | especificação original v1.1 ([requisitos-originais-v1.1.md](requisitos-originais-v1.1.md)), requisitos pedidos nas reuniões de orientação e o código conferido em 24/10/2026 |
| **Matriz de rastreabilidade** | [requisitos.md](requisitos.md): para cada requisito, a rota, a tela e os testes que o cobrem |

---

## 1. Introdução

### 1.1 Propósito

Este documento descreve o que a plataforma Jornada Científica faz: quem a usa, as
funcionalidades oferecidas (requisitos funcionais), as qualidades exigidas (requisitos
não funcionais) e as regras de negócio que valem em todo o sistema. Serve de referência
para a avaliação do trabalho e para a manutenção futura.

### 1.2 Escopo

A plataforma conduz o estudante de graduação pela escrita de um artigo científico em
cinco fases. Em cada fase o aluno lê a orientação do professor, pode assistir ao
trecho do vídeo narrativo da fase, escreve uma parte do artigo e a envia para avaliação. O professor avalia
cada envio, aprovando ou pedindo revisão com um comentário. Pontos de experiência (XP),
níveis, emblemas e benefícios formam a camada de gamificação. Ao final, o aluno edita o
artigo completo e o exporta em LaTeX, pronto para abrir no Overleaf.

| Fase | Nome | Produção do aluno |
|---|---|---|
| 1 | Aprendiz de Título | Título do artigo |
| 2 | Especialista em Introdução e Fundamentação Teórica | 3 a 5 PDFs de artigos relacionados, Introdução e Fundamentação |
| 3 | Arquiteto de Metodologia | Metodologia |
| 4 | Mestre de Resultados | Resultados |
| 5 | Boss Fight: O Criador de Artigos | Resumo, Conclusão e edição final do artigo completo |

**Fora do escopo:** correção automática do conteúdo científico (toda avaliação é feita
por uma pessoa), envio de e-mails, compilação do PDF do artigo no servidor (o aluno
leva o pacote LaTeX ao Overleaf) e uso por estudantes de outras instituições.

### 1.3 Definições

| Termo | Significado |
|---|---|
| Jornada | O progresso de um aluno na plataforma. Cada aluno tem uma jornada. |
| Fase | Uma das cinco etapas macro do curso. Conteúdo configurável em banco. |
| Etapa | Unidade avaliável dentro de uma fase (por exemplo, "Título"). Uma fase tem uma ou mais etapas. |
| Orientação | Texto e anexos que o professor publica para uma fase. |
| Submissão | Registro imutável e numerado de uma produção do aluno para uma etapa. Cada novo envio é uma nova versão. |
| Feedback | Avaliação do professor sobre uma submissão: Aprovada ou Revisão Necessária, com comentário. |
| Missão | Trecho do vídeo narrativo da jornada que abre a fase. Opcional. |
| Valor do momento | O conteúdo que vale hoje para uma etapa: o da submissão aprovada mais recente ou, se nenhuma foi aprovada, o da mais recente enviada. |
| XP | Pontos de experiência ganhos ao ter etapas aprovadas e fases concluídas. Definem o nível. |
| Benefício | Recompensa concreta que o professor oferece por fase (por exemplo, uma conversa de orientação), concedida ao concluir a fase. |

### 1.4 Situação dos requisitos

Cada requisito traz a situação conferida contra o código: **Implementado**, **Parcial**,
**Pendente** ou **Fora do escopo** (decisão registrada, com justificativa).

---

## 2. Descrição geral

### 2.1 Perfis de usuário

| Perfil | Quem é | O que faz |
|---|---|---|
| Aluno | Estudante de graduação da UFPR | Percorre as fases, escreve e envia as produções, acompanha o feedback e as conquistas, usa a biblioteca e a comunidade. Cria a própria conta pelo cadastro público. |
| Professor | Orientador da disciplina | Organiza turmas, publica orientações, avalia as produções dos alunos das suas turmas, cadastra benefícios e materiais e modera a comunidade. A conta é criada por carga administrativa, nunca pelo cadastro público. |

Os dois perfis compartilham conta, notificações, biblioteca (o aluno consulta, o
professor publica) e comunidade. Os casos de uso de cada perfil estão em
`docs/diagramas/casos-de-uso.drawio`.

### 2.2 Ambiente e restrições

- Aplicação web acessada pelo navegador, em telas a partir de 1280 px de largura.
- Frontend em Angular; backend em Java 21 com Spring Boot; banco PostgreSQL 16.
- Backend organizado como monólito modular (ADR-007): um único processo, dividido em
  módulos que só se comunicam por Facades e eventos.
- Arquivos (PDFs, anexos e fotos) guardados no sistema de arquivos do servidor; o banco
  guarda só o caminho (ADR-003).
- A missão de cada fase é um trecho do vídeo narrativo, guardado como arquivo estático do
  frontend (ADR-017). O jogo em RPG Paper Maker (ADR-002) foi substituído.

### 2.3 Premissas e dependências

- Todo aluno precisa estar matriculado numa turma ativa para ter um professor avaliador.
- O conteúdo das fases e etapas (textos, dicas, limites e XP) é cadastrado no banco.
- O vídeo narrativo é produzido fora do sistema, na pasta `video-tcc/`.

---

## 3. Requisitos funcionais

Os requisitos RF01 a RF65 vêm da especificação original; o texto foi mantido, com
ajustes indicados quando o comportamento implementado difere. Os requisitos RF75 a RF88
foram pedidos pelos professores nas reuniões de orientação.

### 3.1 Acesso e conta

| Código | Requisito | Situação |
|---|---|---|
| RF01 | O sistema deve permitir o cadastro de novos usuários mediante e-mail institucional e senha. O cadastro público cria sempre um aluno. | Implementado |
| RF02 | O sistema deve autenticar usuários por meio de e-mail e senha. | Implementado |
| RF03 | O sistema deve permitir a recuperação de senha por e-mail, enviando link de redefinição. | Fora do escopo |
| RF04 | O sistema deve encerrar a sessão do usuário ao acionar a opção "Sair". | Implementado |
| RF05 | O sistema deve exibir o nome, nível atual e pontuação XP acumulada do usuário. | Implementado |
| RF48 | O sistema deve disponibilizar tela de Configurações para que o usuário gerencie as preferências da sua conta. | Implementado |
| RF57 | O sistema deve permitir que o usuário edite seu nome completo nas Configurações. Não há campo de instituição, porque só alunos da UFPR usam a plataforma. | Implementado |
| RF58 | O sistema deve permitir que o usuário faça upload ou alteração de foto de perfil. | Implementado |
| RF59 | O sistema deve permitir que o usuário altere sua senha mediante confirmação da senha atual, nova senha e confirmação da nova senha. | Implementado |
| RF60 | O e-mail institucional deve ser exibido nas Configurações como campo somente leitura, não sendo permitida sua alteração após o cadastro. | Implementado |

### 3.2 Trilha, fases e gamificação

| Código | Requisito | Situação |
|---|---|---|
| RF06 | O sistema deve exibir barra de progresso indicando a evolução do usuário para o próximo nível. | Implementado |
| RF07 | O sistema deve registrar e exibir as medalhas e emblemas conquistados pelo usuário. | Implementado |
| RF08 | O sistema deve evoluir o nível do usuário automaticamente ao atingir o limiar de XP definido para cada nível. | Implementado |
| RF09 | O sistema deve exibir a trilha de aprendizado com todas as fases e seus respectivos estados: concluída, em progresso e bloqueada. | Implementado |
| RF10 | O sistema deve exibir o progresso percentual do usuário na fase atualmente ativa. | Implementado |
| RF11 | O sistema deve permitir que o usuário retome a fase em andamento pelo botão "Continuar" exibido no dashboard. | Implementado |
| RF12 | O sistema deve organizar o conteúdo em fases progressivas e desbloqueá-las sequencialmente conforme a conclusão da fase anterior. | Implementado |
| RF13 | O sistema deve exibir tela de introdução ao início de cada fase, contendo descrição do conteúdo, tempo estimado, recompensas disponíveis e a orientação do professor. | Implementado |
| RF14 | O sistema deve conceder os pontos XP correspondentes ao usuário ao concluir cada fase. | Implementado |
| RF15 | O sistema deve apresentar um stepper de progresso indicando as etapas da fase (Assistir à missão, Escrever, Receber Feedback). | Implementado |
| RF33 | O sistema deve conceder pontos XP ao usuário ao concluir etapas e fases. | Implementado |
| RF34 | O sistema deve desbloquear emblemas exclusivos ao concluir todas as etapas obrigatórias de uma fase. | Implementado |
| RF35 | O sistema deve disponibilizar tela de Conquistas listando todas as medalhas obtidas e as ainda bloqueadas. | Implementado |
| RF36 | O sistema deve notificar o usuário ao subir de nível. | Implementado |
| RF49 | O sistema deve permitir que o usuário revisite fases já concluídas, sem perda de progresso. | Implementado |

### 3.3 Missão

| Código | Requisito | Situação |
|---|---|---|
| RF16 | O sistema deve incorporar o jogo desenvolvido no RPG Paper Maker em um player embutido na interface da plataforma. | Substituído pelo RF91 |
| RF17 | O sistema deve exibir estado de carregamento enquanto a missão é inicializada. | Parcial |
| RF18 | O sistema deve registrar o resultado das escolhas realizadas pelo usuário dentro da missão. | Substituído pelo RF91 |
| RF19 | O sistema deve exibir painel de instruções lateral durante a missão. | Parcial |

O jogo não vai existir. A missão passou a ser um trecho do vídeo narrativo da jornada
(RF91, ADR-017): a tela já toca o vídeo, com o painel de instruções, e fica completa
quando os arquivos de vídeo entrarem.

### 3.4 Produção escrita e avaliação

| Código | Requisito | Situação |
|---|---|---|
| RF20 | O sistema deve apresentar tarefa prática de escrita ao usuário, com enunciado contextualizado ao conteúdo da fase. | Implementado |
| RF21 | O sistema deve disponibilizar campo de texto para a produção escrita, com contador de caracteres visível e limite definido. | Implementado |
| RF22 | O sistema deve oferecer seção expansível de dicas contextuais durante a tarefa de escrita. | Implementado |
| RF23 | O sistema deve permitir que o usuário retorne ao conteúdo introdutório da fase antes de submeter a tarefa. | Implementado |
| RF24 | O sistema deve submeter a produção escrita do usuário para avaliação ao acionar o botão de entrega. | Implementado |
| RF25 | O sistema deve organizar a tarefa de escrita em sub-etapas sequenciais quando a fase exigir múltiplas produções. | Implementado |
| RF26 | O sistema deve disponibilizar ao professor uma interface para visualizar as submissões dos alunos das suas turmas. | Implementado |
| RF27 | O sistema deve permitir que o professor registre o resultado da avaliação de cada submissão, classificando-a como Aprovada ou Revisão Necessária. | Implementado |
| RF28 | O sistema deve permitir que o professor insira um texto de feedback construtivo ao avaliar uma submissão. | Implementado |
| RF29 | O sistema deve notificar o aluno quando sua submissão for avaliada pelo professor. | Implementado |
| RF30 | Em caso de aprovação, o sistema deve exibir ao aluno mensagem de confirmação, o texto submetido e a atualização de XP obtida. | Implementado |
| RF31 | Em caso de revisão necessária, o sistema deve exibir ao aluno o texto submetido acompanhado do feedback do professor. | Implementado |
| RF32 | Em caso de revisão necessária, o sistema deve oferecer ao aluno as opções de rever o conteúdo introdutório ou tentar novamente. | Implementado |

### 3.5 Biblioteca

| Código | Requisito | Situação |
|---|---|---|
| RF37 | O sistema deve permitir que o professor faça upload de arquivos de apoio para a Biblioteca (PDFs, vídeos, planilhas). | Implementado |
| RF38 | O sistema deve permitir que o professor organize os materiais por categorias ou fases do curso. | Implementado |
| RF39 | O sistema deve permitir que o professor exclua ou substitua arquivos publicados. | Implementado |
| RF40 | O sistema deve exibir aos alunos a listagem dos materiais disponíveis. | Implementado |
| RF41 | O sistema deve permitir que o aluno faça download dos arquivos disponíveis. | Implementado |
| RF50 | O sistema deve disponibilizar busca textual para filtrar materiais por nome ou descrição. | Implementado |
| RF51 | O sistema deve exibir materiais recomendados com base na fase atual do aluno. | Implementado |
| RF52 | O sistema deve permitir a visualização de vídeos diretamente na plataforma, sem download. | Implementado |
| RF53 | O sistema deve permitir que o professor alterne a visibilidade de cada material entre Visível e Oculto. | Implementado |
| RF54 | O sistema deve exibir ao professor estatísticas da Biblioteca: total de materiais, distribuição por fase e material mais acessado. | Implementado |
| RF55 | O sistema deve registrar e exibir a contagem de downloads e visualizações de cada material. | Implementado |
| RF56 | O sistema deve permitir que o professor edite os metadados de um material publicado (título, fase e tipo). | Implementado |

### 3.6 Comunidade

| Código | Requisito | Situação |
|---|---|---|
| RF42 | O sistema deve permitir que o usuário crie postagens no fórum, informando título, fase relacionada e conteúdo. | Implementado |
| RF43 | O sistema deve exibir as postagens em ordem cronológica decrescente. | Implementado |
| RF44 | O sistema deve permitir que o usuário visualize o conteúdo completo de uma postagem. | Implementado |
| RF45 | O sistema deve permitir que qualquer usuário autenticado comente em postagens. | Implementado |
| RF46 | O sistema deve permitir que o autor exclua sua própria postagem ou comentário. | Implementado |
| RF47 | O sistema deve permitir que o professor exclua qualquer postagem ou comentário. | Implementado |
| RF61 | O sistema deve permitir que o professor fixe postagens no topo da listagem. | Implementado |
| RF62 | O sistema deve oferecer editor com formatação básica na criação de postagens: negrito, itálico, lista e link. | Implementado |
| RF63 | O sistema deve limitar o conteúdo de uma postagem a 5.000 palavras, com contador visível. | Implementado |
| RF64 | O sistema deve limitar comentários a 500 caracteres, com contador visível. | Implementado |
| RF65 | O sistema deve exibir o tempo relativo de publicação (por exemplo, "Há 1 hora"). | Implementado |

### 3.7 Requisitos vindos da orientação

| Código | Requisito | Situação |
|---|---|---|
| RF75 | O professor deve ver os alunos cadastrados sem turma ativa e matriculá-los na turma escolhida, sem precisar saber o e-mail do aluno. | Implementado |
| RF76 | O professor deve cadastrar benefícios por fase (título, descrição e anexo opcional), que valem para todas as suas turmas e podem ser desativados e reativados. | Implementado |
| RF77 | Ao concluir uma fase pela primeira vez, o aluno deve receber os benefícios ativos do seu professor para aquela fase. A introdução da fase mostra os benefícios disponíveis. | Implementado |
| RF78 | O professor dono do benefício deve poder marcar que o aluno já o utilizou, e desfazer a marcação; as duas ações ficam registradas. | Implementado |
| RF79 | Aluno e professor devem ter uma central de notificações dentro do sistema: sino com contador de não lidas e página com a lista completa. | Implementado |
| RF80 | Toda submissão, em qualquer versão, deve notificar o professor da turma do aluno. | Implementado |
| RF81 | A matrícula numa turma deve notificar o aluno de que a jornada está liberada. | Implementado |
| RF82 | Cada benefício concedido deve gerar uma notificação para o aluno. | Implementado |
| RF83 | O professor deve poder cadastrar, alterar e remover um número de WhatsApp no perfil (opcional, só números do Brasil). | Implementado |
| RF84 | No benefício marcado para resgate pelo WhatsApp, o aluno deve ter um botão que abre o WhatsApp do professor com uma mensagem padrão já escrita. | Implementado |
| RF85 | A Fase 5 deve ter as etapas Resumo (500 a 1.500 caracteres) e Conclusão (1.000 a 6.000 caracteres), avaliadas como as demais. | Implementado |
| RF86 | O sistema deve montar o artigo completo a partir do valor do momento de cada seção, permitir ao aluno ajustar cada seção e enviar o resultado final para avaliação, com pré-visualização e exportação em LaTeX. | Implementado |
| RF87 | O professor deve criar turmas e matricular alunos. Cada aluno tem no máximo uma matrícula ativa. | Implementado |
| RF88 | Na Fase 2, o aluno deve enviar de 3 a 5 PDFs de artigos relacionados como uma produção avaliada pelo professor. | Implementado |
| RF91 | Antes de produzir, o aluno deve poder assistir ao trecho do vídeo narrativo da fase, com legenda, podendo pular a qualquer momento. Substitui o RF16 e o RF18. | Parcial |

### 3.8 Capacidades implementadas a confirmar com a orientação

O sistema já faz o que está abaixo, com testes, mas nenhum texto da especificação
original descreve. Estão listadas para a orientadora decidir se viram requisito
funcional, não funcional ou regra de negócio.

| Código | Capacidade | Situação |
|---|---|---|
| RF69 | Histórico de todas as versões enviadas numa etapa, com o feedback de cada uma e a indicação do valor do momento. | Implementado |
| RF70 | Reabertura de etapa aprovada: enviar nova versão devolve a etapa para análise e exige nova aprovação, sem retirar o XP. | Implementado |
| RF72 | Exclusão de anexo da orientação pelo professor. | Implementado |
| RF73 | O XP não é creditado duas vezes pela mesma etapa ou fase. | Implementado |
| RF74 | Arquivo de produção do aluno só pode ser baixado pelo próprio aluno e pelo professor dele. | Implementado |

---

## 4. Requisitos não funcionais

| Código | Categoria | Requisito | Situação |
|---|---|---|---|
| RNF01 | Usabilidade | A interface deve manter padrão visual consistente em todas as telas: mesmos componentes, paleta e tipografia. | Implementado |
| RNF02 | Usabilidade | O sistema deve exibir indicadores de progresso (steppers, barras e percentuais) no fluxo de aprendizado. | Implementado |
| RNF03 | Usabilidade | As mensagens devem ser claras, construtivas e orientadas à ação do aluno. | Implementado |
| RNF04 | Desempenho | O vídeo da missão deve começar a tocar em no máximo 5 segundos em banda larga padrão. | Pendente (medido quando os vídeos entrarem) |
| RNF05 | Desempenho | As transições entre telas devem ocorrer em no máximo 2 segundos. | Implementado (medido: pior caso 1,1 s) |
| RNF06 | Desempenho | O upload deve suportar arquivos de até 50 MB por envio. | Implementado |
| RNF07 | Segurança | As senhas devem ser armazenadas com algoritmo de hash seguro (BCrypt). | Implementado |
| RNF08 | Segurança | O acesso deve ser restrito a usuários autenticados, com sessão por token JWT. | Implementado |
| RNF09 | Segurança | A comunicação entre cliente e servidor deve usar exclusivamente HTTPS. | Pendente (depende do ambiente implantado) |
| RNF10 | Segurança | A área do professor deve ser restrita por perfil de acesso. | Implementado |
| RNF11 | Compatibilidade | O sistema deve funcionar nas versões correntes de Chrome, Firefox, Edge e Safari. | Implementado (homologado em Chrome, Edge, Firefox e no motor WebKit; falta o Safari num Mac) |
| RNF12 | Compatibilidade | A interface deve se adaptar a telas desktop a partir de 1280 px de largura. | Implementado (homologado em 1280 a 1920 px) |
| RNF13 | Manutenibilidade | O código deve seguir organização em camadas, facilitando manutenção e evolução. Atendido como monólito modular (ADR-007). | Implementado |
| RNF14 | Manutenibilidade | O conteúdo das fases (textos, enunciados, dicas, limites e XP) deve ser configurável sem alterar o código. | Implementado |
| RNF15 | Disponibilidade | O sistema deve ter disponibilidade mínima de 95% durante o período letivo. | Pendente (depende do ambiente implantado) |
| RNF16 | Escalabilidade | O sistema deve suportar ao menos 100 usuários simultâneos sem degradação perceptível. | Pendente (sem teste de carga) |

---

## 5. Regras de negócio

Valem em todo o sistema. As regras RN01 a RN06 vieram da orientação acadêmica e não são
negociáveis; as demais foram decididas ao longo do desenvolvimento e estão registradas
nos ADRs ou nas reuniões de orientação.

| Código | Regra |
|---|---|
| RN01 | **Submissão é imutável.** Um envio nunca é alterado; cada nova tentativa é uma nova submissão, com o número de versão seguinte. |
| RN02 | **Histórico é permanente.** Submissões e feedbacks nunca são apagados nem sobrescritos; o aluno vê toda a evolução do trabalho. |
| RN03 | **Aprovação é reversível pelo aluno.** Ao enviar nova versão de uma etapa aprovada, ela volta para análise e precisa de nova aprovação. O XP já concedido não é removido. |
| RN04 | **Valor do momento.** O conteúdo que vale para uma etapa é o da submissão aprovada mais recente; sem nenhuma aprovada, o da mais recente enviada. |
| RN05 | **Conteúdo configurável.** Fases e etapas são cadastradas no banco, nunca fixadas no código. |
| RN06 | **Acesso por papel.** O aluno só vê a própria jornada; o professor só vê e avalia alunos das suas turmas. |
| RN07 | **A avaliação é sempre humana.** O sistema não corrige o conteúdo científico; toda submissão é avaliada por um professor. |
| RN08 | **Uma turma ativa por aluno.** O aluno tem no máximo uma matrícula ativa, e é o professor dessa turma quem o avalia. |
| RN09 | **Etapas em sequência.** Dentro de uma fase, a etapa seguinte é liberada quando a anterior já foi aprovada ao menos uma vez (orientação de 21/09/2026). |
| RN10 | **Fases em sequência.** Uma fase é liberada quando todas as etapas obrigatórias da anterior já foram aprovadas ao menos uma vez. Uma fase liberada nunca volta a ser bloqueada. |
| RN11 | **Avaliação da versão mais recente.** O professor avalia só a versão mais recente de uma etapa, e cada versão uma única vez. |
| RN12 | **Revisão exige comentário.** Pedir revisão sem comentário é recusado; na aprovação, o comentário é opcional. |
| RN13 | **XP uma vez só.** Cada etapa e cada fase creditam XP uma única vez por aluno, mesmo que sejam reaprovadas (ADR-005). |
| RN14 | **Benefício na primeira conclusão.** O aluno recebe os benefícios ativos da fase na primeira vez em que a conclui. A concessão não é retroativa nem é retirada se a fase for reaberta (ADR-009). |
| RN15 | **Benefício concedido não muda.** Depois da primeira concessão, o benefício não pode ser editado nem excluído, só desativado. |
| RN16 | **O artigo final não altera as fases.** Os ajustes feitos na edição final ficam só no artigo final; as submissões das etapas de origem não mudam (ADR-014). |
| RN17 | **Citações só das próprias referências.** O texto só pode citar referências cadastradas pelo próprio aluno (ADR-012). |
| RN18 | **Conta de professor não é criada pelo cadastro público.** O cadastro cria sempre um aluno; professores são cadastrados por carga administrativa. |

---

## 6. Rastreabilidade

| Artefato | Onde |
|---|---|
| Requisito → rota da API, tela e testes | [requisitos.md](requisitos.md), Parte 1 |
| Casos de uso por perfil, com os RFs de cada um | `docs/diagramas/casos-de-uso.drawio` e PNGs em `docs/diagramas/png/` |
| Regras RN03, RN09 e RN10 em forma de máquina de estados | `docs/diagramas/diagrama-de-estados.drawio` |
| Fluxos de envio, avaliação e XP | `docs/diagramas/diagramas-de-sequencia.drawio` |
| Decisões de arquitetura citadas | `docs/decisoes/` (ADR-001 a ADR-017) |
| Código | o Javadoc de cada endpoint cita o RF que ele atende |

## 7. Resumo

| Grupo | Total | Implementado | Parcial | Pendente | Fora do escopo |
|---|---|---|---|---|---|
| RF01–RF65 (especificação original) | 65 | 60 | 2 | 0 | 3 |
| RF75–RF88 (orientação) | 14 | 14 | 0 | 0 | 0 |
| RNF01–RNF16 | 16 | 9 | 1 | 6 | 0 |

O jogo (RF16 e RF18) foi substituído pelo vídeo narrativo (RF91, ADR-017) e conta como
fora do escopo. A recuperação de senha por e-mail
(RF03) ficou fora do escopo da entrega: exige servidor de e-mail e um ambiente
implantado, que ainda não está definido. Enquanto isso, a senha esquecida é redefinida
por quem administra o sistema, direto no banco (manual de implantação, seção 8.1). Uma
alternativa sem e-mail, com link de redefinição gerado pelo professor, ficou registrada
como trabalho futuro (`requisitos.md`, seção 1.5). Os
requisitos da orientação estão todos implementados. Os pendentes não funcionais dependem da medição do vídeo ou de um ambiente implantado onde se possa
medir.
