# Requisitos originais v1.1 — Jornada Científica

Este arquivo registra a especificação original fornecida para o projeto. Ele é uma **fonte histórica** e não substitui `docs/requisitos.md`, que descreve o comportamento atualmente sustentado pelo código.

Quando houver divergência, use a seguinte leitura:

- este arquivo = **o que foi especificado originalmente**;
- `docs/requisitos.md` = **o que o código atual sustenta**;
- ADRs = **decisões tomadas durante a evolução**;
- `docs/estado-da-implementacao.md` = **retrato do que já existe**.

## Requisitos funcionais

| Código | Descrição original |
|---|---|
| RF01 | O sistema deve permitir o cadastro de novos usuários mediante e-mail institucional e senha. |
| RF02 | O sistema deve autenticar usuários por meio de e-mail e senha. |
| RF03 | O sistema deve permitir a recuperação de senha por e-mail, enviando link de redefinição. |
| RF04 | O sistema deve encerrar a sessão do usuário ao acionar a opção 'Sair'. |
| RF05 | O sistema deve exibir o nome, nível atual e pontuação XP acumulada do usuário. |
| RF06 | O sistema deve exibir barra de progresso indicando a evolução do usuário para o próximo nível. |
| RF07 | O sistema deve registrar e exibir as medalhas e emblemas conquistados pelo usuário. |
| RF08 | O sistema deve evoluir o nível do usuário automaticamente ao atingir o limiar de XP definido para cada nível. |
| RF09 | O sistema deve exibir a trilha de aprendizado com todas as fases e seus respectivos estados: concluída, em progresso e bloqueada. |
| RF10 | O sistema deve exibir o progresso percentual do usuário na fase atualmente ativa. |
| RF11 | O sistema deve permitir que o usuário retome a fase em andamento pelo botão 'Continuar' exibido no dashboard. |
| RF12 | O sistema deve organizar o conteúdo em fases progressivas e desbloqueá-las sequencialmente conforme a conclusão da fase anterior. |
| RF13 | O sistema deve exibir tela de introdução ao início de cada fase, contendo descrição do conteúdo, tempo estimado e recompensas disponíveis. |
| RF14 | O sistema deve conceder os pontos XP correspondentes ao usuário ao concluir cada fase. |
| RF15 | O sistema deve apresentar um stepper de progresso indicando as etapas da fase (Jogar Missão, Escrever, Receber Feedback) para orientar o usuário durante o fluxo. |
| RF16 | O sistema deve incorporar o jogo desenvolvido no RPGPaperMaker em um player embutido na interface da plataforma. |
| RF17 | O sistema deve exibir estado de carregamento enquanto o jogo interativo é inicializado. |
| RF18 | O sistema deve registrar o resultado das escolhas realizadas pelo usuário dentro da missão, utilizando esse dado para compor a pontuação final da etapa. |
| RF19 | O sistema deve exibir painel de instruções lateral durante a missão interativa, orientando o usuário sobre como interagir com o jogo. |
| RF20 | O sistema deve apresentar tarefa prática de escrita ao usuário após a conclusão da missão interativa, com enunciado contextualizado ao conteúdo da fase. |
| RF21 | O sistema deve disponibilizar campo de texto para entrada da produção escrita do usuário, com contador de caracteres visível e limite definido. |
| RF22 | O sistema deve oferecer seção expansível de dicas contextuais durante a realização da tarefa de escrita. |
| RF23 | O sistema deve permitir que o usuário retorne ao conteúdo introdutório da fase antes de submeter a tarefa. |
| RF24 | O sistema deve submeter a produção escrita do usuário para avaliação ao acionar o botão de entrega. |
| RF25 | O sistema deve organizar a tarefa de escrita em sub-etapas sequenciais quando a fase exigir múltiplas produções (ex.: Título, Resumo e Palavras-chave). |
| RF26 | O sistema deve disponibilizar ao professor uma interface para visualizar todas as submissões de tarefas realizadas pelos alunos. |
| RF27 | O sistema deve permitir que o professor registre o resultado da avaliação de cada submissão, classificando-a como Aprovada ou Revisão Necessária. |
| RF28 | O sistema deve permitir que o professor insira um texto de feedback construtivo ao avaliar uma submissão. |
| RF29 | O sistema deve notificar o aluno quando sua submissão for avaliada pelo professor. |
| RF30 | Em caso de aprovação, o sistema deve exibir ao aluno mensagem de confirmação, o texto submetido e a atualização de XP obtida. |
| RF31 | Em caso de revisão necessária, o sistema deve exibir ao aluno o texto submetido acompanhado do feedback registrado pelo professor. |
| RF32 | Em caso de revisão necessária, o sistema deve disponibilizar ao aluno as opções de rever o conteúdo introdutório ou tentar novamente a tarefa. |
| RF33 | O sistema deve conceder pontos XP ao usuário ao concluir etapas e fases. |
| RF34 | O sistema deve desbloquear emblemas exclusivos ao concluir todas as etapas obrigatórias de uma fase. |
| RF35 | O sistema deve disponibilizar tela de Conquistas listando todas as medalhas obtidas e as ainda bloqueadas. |
| RF36 | O sistema deve notificar o usuário ao subir de nível. |
| RF37 | O sistema deve permitir que o professor faça upload de arquivos de apoio para a Biblioteca (ex.: PDFs, vídeos, planilhas). |
| RF38 | O sistema deve permitir que o professor organize os materiais da Biblioteca por categorias ou fases do curso. |
| RF39 | O sistema deve permitir que o professor exclua ou substitua arquivos previamente publicados na Biblioteca. |
| RF40 | O sistema deve exibir aos alunos a listagem dos materiais disponíveis na Biblioteca. |
| RF41 | O sistema deve permitir que o aluno faça download dos arquivos disponíveis na Biblioteca. |
| RF42 | O sistema deve permitir que o usuário crie postagens no fórum da Comunidade, informando título, fase relacionada e conteúdo. |
| RF43 | O sistema deve exibir a listagem de postagens do fórum em ordem cronológica decrescente. |
| RF44 | O sistema deve permitir que o usuário visualize o conteúdo completo de uma postagem ao selecioná-la. |
| RF45 | O sistema deve permitir que qualquer usuário autenticado comente em postagens do fórum, inserindo texto como resposta. |
| RF46 | O sistema deve permitir que o autor exclua sua própria postagem ou comentário. |
| RF47 | O sistema deve permitir que o professor exclua qualquer postagem ou comentário do fórum. |
| RF48 | O sistema deve disponibilizar tela de Configurações para que o usuário gerencie as preferências da sua conta. |
| RF49 | O sistema deve permitir que o usuário revisite fases já concluídas por meio do botão 'Revisitar' na tela de Módulos, sem perda de progresso. |
| RF50 | O sistema deve disponibilizar campo de busca textual na Biblioteca para filtrar materiais por nome ou descrição. |
| RF51 | O sistema deve exibir seção de materiais recomendados com base na fase atual do aluno. |
| RF52 | O sistema deve permitir a visualização de materiais em vídeo diretamente na plataforma, sem necessidade de download. |
| RF53 | O sistema deve permitir que o professor alterne a visibilidade de cada material entre Visível e Oculto sem necessidade de excluí-lo. |
| RF54 | O sistema deve exibir ao professor painel com estatísticas da Biblioteca: total de materiais, distribuição por fase e material mais acessado. |
| RF55 | O sistema deve registrar e exibir a contagem de downloads e visualizações individuais de cada material. |
| RF56 | O sistema deve permitir que o professor edite os metadados de um material já publicado (título, fase associada e tipo). |
| RF57 | O sistema deve permitir que o usuário edite seu nome completo e instituição nas Configurações. |
| RF58 | O sistema deve permitir que o usuário faça upload ou alteração de foto de perfil. |
| RF59 | O sistema deve permitir que o usuário altere sua senha mediante confirmação da senha atual, nova senha e confirmação da nova senha. |
| RF60 | O e-mail institucional deve ser exibido nas Configurações como campo somente leitura, não sendo permitida sua alteração após o cadastro. |
| RF61 | O sistema deve permitir que o professor fixe postagens no topo da listagem do fórum. |
| RF62 | O sistema deve disponibilizar editor de texto com formatação básica na criação de postagens: negrito, itálico, lista e inserção de link. |
| RF63 | O sistema deve limitar o conteúdo de uma postagem a 5000 palavras, exibindo contador visível. |
| RF64 | O sistema deve limitar comentários a 500 caracteres, com contador visível durante a digitação. |
| RF65 | O sistema deve exibir o tempo relativo de publicação de cada comentário (ex.: 'Há 1 hora'). |

## Requisitos não funcionais

| Código | Categoria | Descrição original |
|---|---|---|
| RNF01 | Usabilidade | A interface deve manter padrão visual consistente em todas as telas, utilizando os mesmos componentes, paleta de cores e tipografia. |
| RNF02 | Usabilidade | O sistema deve exibir indicadores de progresso (steppers, barras e percentuais) em todas as etapas do fluxo de aprendizado. |
| RNF03 | Usabilidade | As mensagens de feedback devem ser redigidas de forma clara, construtiva e orientada à ação do aluno. |
| RNF04 | Desempenho | O player da missão interativa (RPGPaperMaker) deve inicializar em no máximo 5 segundos em conexão de banda larga padrão. |
| RNF05 | Desempenho | As transições entre telas e etapas do fluxo devem ocorrer em no máximo 2 segundos. |
| RNF06 | Desempenho | O upload de arquivos para a Biblioteca deve suportar arquivos de até 50 MB por envio. |
| RNF07 | Segurança | As senhas dos usuários devem ser armazenadas utilizando algoritmo de hash seguro (ex.: BCrypt). |
| RNF08 | Segurança | O acesso às funcionalidades da plataforma deve ser restrito a usuários autenticados, com gerenciamento de sessão por tokens (JWT ou similar). |
| RNF09 | Segurança | As comunicações entre cliente e servidor devem ser realizadas exclusivamente via protocolo HTTPS. |
| RNF10 | Segurança | O acesso à interface administrativa do professor deve ser restrito por perfil de acesso diferenciado. |
| RNF11 | Compatibilidade | O sistema deve ser compatível com os principais navegadores modernos: Google Chrome, Mozilla Firefox, Microsoft Edge e Safari, nas versões correntes. |
| RNF12 | Compatibilidade | A interface deve ser responsiva, adaptando-se adequadamente a resoluções de tela desktop (mínimo 1280px de largura). |
| RNF13 | Manutenibilidade | O código-fonte deve seguir organização em camadas (ex.: MVC ou Clean Architecture), facilitando manutenção e evolução do sistema. |
| RNF14 | Manutenibilidade | O conteúdo das fases (textos introdutórios, enunciados de tarefas e dicas) deve ser configurável sem necessidade de alteração no código-fonte. |
| RNF15 | Disponibilidade | O sistema deve apresentar disponibilidade mínima de 95% durante o período letivo da instituição. |
| RNF16 | Escalabilidade | A arquitetura do sistema deve suportar o acesso simultâneo de ao menos 100 usuários sem degradação perceptível de desempenho. |

## Observação de rastreabilidade

A especificação original também associa os requisitos às telas de login, cadastro, recuperação de senha, menu lateral, Hub Central, Módulos, Conquistas, introdução de fase, missão interativa, tarefa de escrita, feedback, avaliação do professor, Biblioteca, Comunidade e Configurações.

Ao transformar estes requisitos em issues, não criar obrigatoriamente uma issue por código. Requisitos que fazem parte da mesma fatia vertical podem ser atendidos por uma única história, desde que todos os códigos relacionados permaneçam rastreáveis nos critérios de aceitação e nos testes.