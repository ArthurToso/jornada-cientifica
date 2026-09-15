# Modelagem inicial — Jornada Científica

Este documento registra a modelagem fornecida nos artefatos iniciais do TCC. Ele é histórico: mostra como o sistema foi concebido antes da arquitetura atual em monólito modular.

## 1. Casos de uso iniciais

### Autenticação

O diagrama inicial apresenta os seguintes casos de uso:

- cadastrar nova conta;
- validar e-mail institucional;
- realizar login;
- autenticar credenciais;
- gerenciar sessão;
- recuperar senha;
- sair do sistema.

### Trilha, tarefas e comunidade

Para o aluno, a modelagem inicial contempla:

- acompanhar evolução e conquistas;
- submeter produção textual;
- validar regras de submissão;
- realizar missão interativa;
- acessar trilha de módulos;
- consultar biblioteca;
- interagir no fórum.

Para o professor, contempla:

- moderar fórum;
- gerenciar acervo da biblioteca;
- avaliar submissões pendentes;
- acompanhar evolução do aluno;
- atribuir pontos de XP;
- desbloquear fase ou medalha.

## 2. Modelo de dados inicial

O diagrama de dados original modela conceitos de usuário, fase, tarefa, submissão, material, medalha, postagem e comentário, entre outros relacionamentos.

Esse modelo não deve ser tratado como schema atual. Durante a implementação, a propriedade dos dados foi reorganizada por módulos (`identidade`, `jornada`, `submissao`, `arquivo`, `gamificacao`, `turma` etc.), com migrations Flyway e sem foreign keys cruzando fronteiras de módulo.

### Valor histórico

O modelo inicial continua útil para:

- demonstrar a evolução da solução;
- rastrear quais conceitos já estavam previstos antes da implementação;
- explicar por que alguns relacionamentos foram redesenhados;
- comparar a modelagem acadêmica inicial com o modelo persistente efetivo.

## 3. Diagrama de classes inicial

A primeira proposta seguia uma organização clássica Controller → Service → entidade/repository.

### Autenticação

- `AuthController`
- `AuthService`
- `Usuario`

O controller previa operações de login, cadastro e recuperação de senha. O service concentrava autenticação e cadastro, com repositório de usuário, utilitário JWT e encoder de senha.

### Avaliação

- `AvaliacaoController`
- `AvaliacaoService`
- `Submissao`
- `GamificacaoService`

A proposta inicial acoplava a avaliação à atualização de gamificação de maneira mais direta. A implementação atual evoluiu para eventos entre módulos, principalmente para concessão de XP e emblemas.

### Comunidade

- `ForumController`
- `ForumService`
- `Postagem`

### Biblioteca

- `BibliotecaController`
- `BibliotecaService`
- `Material`

Os módulos `biblioteca` e `comunidade` continuam previstos, mas ainda não possuem implementação funcional completa no estado atual do repositório.

## 4. Fluxo inicial de login

O diagrama de sequência original descreve:

1. usuário informa e-mail e senha no frontend;
2. frontend envia `POST /api/auth/login`;
3. controller chama o service;
4. service busca usuário por e-mail;
5. senha é validada com BCrypt;
6. token JWT é gerado em caso válido;
7. frontend armazena token e redireciona para o dashboard;
8. credencial inválida retorna erro de autenticação.

### Evolução

O princípio permanece no sistema atual, embora o frontend final seja Angular e a implementação use `JwtAuthenticationFilter`, `SecurityContext` e regras por papel.

## 5. Fluxo inicial da missão interativa

O diagrama original descreve:

1. aluno seleciona `Jogar Missão`;
2. frontend inicializa o player do jogo;
3. estado de carregamento permanece até o jogo estar pronto;
4. aluno toma decisões na missão;
5. o jogo sinaliza conclusão e envia dados de pontuação/escolhas;
6. frontend envia o resultado ao backend;
7. backend persiste escolhas e atualiza XP;
8. aluno recebe XP e segue para a tarefa.

### Evolução e divergência importante

Esse fluxo não é o comportamento implementado hoje. A tela de missão existe como passo do percurso, mas a integração real do RPG Paper Maker ainda está pendente.

Além disso, a arquitetura atual trata gamificação como módulo dono do XP e reage a eventos de domínio. Portanto, qualquer implementação de resultado da missão deve ser reconciliada com o ADR-005 e com a regra atual de avaliação humana antes de atribuir XP diretamente.

## 6. Fluxo inicial de submissão e avaliação

O diagrama original descreve:

1. aluno escreve e envia a produção;
2. backend cria uma submissão pendente;
3. professor acessa avaliações pendentes;
4. professor escreve feedback e escolhe aprovação ou revisão;
5. backend atualiza o estado da submissão;
6. gamificação adiciona XP quando aplicável;
7. o sistema confirma a avaliação e informa o aluno.

### Evolução

A implementação atual refinou esse fluxo:

- submissão é imutável e versionada;
- feedback pertence a uma submissão específica;
- nova tentativa cria nova linha, não atualiza conteúdo anterior;
- uma etapa aprovada pode voltar a `EM_ANALISE` com nova versão;
- a gamificação reage a eventos e evita crédito duplicado;
- professor só avalia alunos vinculados às suas turmas.

## 7. Decisões que surgiram depois da modelagem inicial

A implementação acrescentou decisões arquiteturais que não estavam explícitas nos diagramas originais:

- monólito modular;
- Facades como contratos síncronos entre módulos;
- eventos Spring entre módulos;
- ausência de foreign keys cruzando módulos;
- UUIDs opacos entre fronteiras;
- Flyway como única fonte de evolução de schema;
- submissões imutáveis e versionadas;
- `turma` como dona do vínculo professor-aluno;
- `gamificacao` como dona do XP.

## 8. Uso deste documento

Ao criar issues históricas, este documento serve como evidência de que uma atividade de modelagem ocorreu antes da implementação.

Ao criar novas features, não use a modelagem inicial como contrato técnico vigente sem verificar:

1. requisitos originais;
2. `CLAUDE.md` e `AGENTS.md`;
3. ADRs aceitos;
4. estado atual do código e testes.

Divergências entre esta modelagem e o código atual devem ser descritas como evolução da solução, não tratadas automaticamente como defeito.