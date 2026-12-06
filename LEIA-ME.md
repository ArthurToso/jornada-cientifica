# LEIA-ME — Jornada Científica

Instruções de instalação e configuração do código-fonte da **Jornada Científica**,
plataforma web gamificada para o ensino da escrita de artigos científicos
(TCC do curso de Tecnologia em Análise e Desenvolvimento de Sistemas, UFPR).

O sistema tem três partes, que rodam na mesma máquina:

| Parte | Tecnologia | Endereço |
|---|---|---|
| Banco de dados | PostgreSQL 16, em container Docker | `localhost:5433`, banco `jornada_cientifica` |
| Backend (API) | Java 21 com Spring Boot | `http://localhost:8080/api` |
| Frontend | Angular 20 | `http://localhost:4200` |

O banco é criado e atualizado automaticamente pelo Flyway quando o backend sobe: não há
script SQL para rodar à mão.

---

## 1. Pré-requisitos

| Ferramenta | Versão | Observação |
|---|---|---|
| Git | qualquer recente | para baixar o código |
| Docker Desktop | qualquer recente | precisa estar **aberto** antes de começar |
| JDK (Java) | 21 | |
| Node.js | 20.19 ou mais novo, 22.12 ou mais novo, ou 24 | exigência do Angular 20 |
| Maven e Angular CLI | qualquer recente | **só** para o script da seção 3. O passo a passo da seção 4 não precisa deles |

Para instalar a Angular CLI: `npm install -g @angular/cli`.

---

## 2. Obter o código

```
git clone https://github.com/ArthurToso/jornada-cientifica.git
cd jornada-cientifica
```

Se o código veio em um arquivo `.zip`, basta descompactar e abrir um terminal na pasta
descompactada.

---

## 3. Instalação rápida (Windows)

No PowerShell, na raiz do projeto:

```powershell
.\subir.ps1
```

O script confere os pré-requisitos, cria o arquivo de configuração `backend/.env` (se
ainda não existir), instala as dependências do frontend na primeira vez (leva alguns
minutos), sobe o banco e abre uma janela para o backend e outra para o frontend.

Quando terminar, acesse **http://localhost:4200** e entre com uma das contas da seção 5.

Se o PowerShell bloquear o script por política de execução, rode antes, na mesma janela:
`Set-ExecutionPolicy -Scope Process Bypass`.

---

## 4. Instalação passo a passo (Windows, Linux ou macOS)

Use este caminho fora do Windows ou se o script da seção 3 falhar.

### 4.1 Banco de dados

```
docker compose up -d
docker compose ps
```

Espere o serviço `postgres` aparecer como `healthy`.

### 4.2 Configuração do backend

Crie o arquivo `backend/.env` a partir do exemplo:

```
# Windows (PowerShell)
Copy-Item backend\.env.example backend\.env

# Linux/macOS
cp backend/.env.example backend/.env
```

### 4.3 Backend

```
cd backend

# Windows (PowerShell)
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local,demo'

# Linux/macOS
./mvnw spring-boot:run -Dspring-boot.run.profiles=local,demo
```

Na primeira vez, o Maven baixa as dependências e o Flyway cria as tabelas. O backend
está pronto quando o log mostra `Started JornadaCientificaApplication`.

### 4.4 Frontend

Em outro terminal:

```
cd frontend
npm install
npm start
```

Acesse **http://localhost:4200**.

---

## 5. Contas de demonstração

Com os perfis `local,demo`, estas contas são criadas na primeira subida. A senha de
todas é `senha123`.

| E-mail | Papel |
|---|---|
| `profa@ufpr.br` | Professora, com uma turma, alunos e produções de exemplo |
| `professor@ufpr.br` | Professor, sem turma |
| `aluno1@ufpr.br`, `aluno2@ufpr.br`, `aluno3@ufpr.br` | Aluno |

Novos alunos podem se cadastrar pela tela de cadastro. Contas de professor não são
criadas pelo cadastro público.

---

## 6. Configuração

### 6.1 Arquivo `backend/.env`

Guarda o segredo que assina os tokens de login (`JORNADA_JWT_SEGREDO`). O arquivo não
vai para o repositório e, sem ele, o backend **não sobe**. O valor do `.env.example`
serve para uso local; em qualquer outro ambiente, use um valor longo e aleatório.

### 6.2 Propriedades do backend

Ficam em `backend/src/main/resources/application.yml` e `application-local.yml`.

| Propriedade | Para quê | Valor local |
|---|---|---|
| `spring.datasource.url`, `username`, `password` | conexão com o banco | `jdbc:postgresql://localhost:5433/jornada_cientifica`, `jornada`, `jornada` |
| `jornada.jwt.segredo` | segredo dos tokens de login | lido de `JORNADA_JWT_SEGREDO` |
| `jornada.jwt.expiracao-minutos` | validade do login | `120` |
| `jornada.arquivos.diretorio` | pasta dos PDFs, anexos e fotos enviados | `./dados/arquivos` (dentro de `backend/`) |
| `jornada.cors.origens` | endereço do frontend autorizado a chamar a API | `http://localhost:4200` |
| `spring.servlet.multipart.max-file-size` | tamanho máximo de um arquivo enviado | `50MB` |

Qualquer propriedade pode ser sobrescrita por variável de ambiente, em maiúsculas e
trocando ponto e hífen por sublinhado. Exemplos: `SPRING_DATASOURCE_URL`,
`JORNADA_ARQUIVOS_DIRETORIO`, `JORNADA_CORS_ORIGENS`.

### 6.3 Perfis do Spring

| Perfil | O que carrega |
|---|---|
| `local` | as configurações da tabela acima, as 5 fases com suas etapas, a frase da jornada e as contas `professor@ufpr.br`, `aluno1` e `aluno2`; sozinho (sem o `demo`), também uma turma do professor com os dois alunos |
| `demo` | (junto com `local`) a professora `profa@ufpr.br`, uma turma, orientações e submissões de exemplo |

Sem o perfil `local`, a trilha de fases aparece vazia e não há usuários para entrar.

### 6.4 Frontend

- O endereço da API fica em `frontend/src/app/nucleo/api.ts` (`http://localhost:8080/api`).
- Os vídeos das missões já vêm no código, em `frontend/public/videos/`. Para esconder a
  missão, troque `MISSAO_HABILITADA` para `false` em `frontend/src/app/nucleo/configuracao.ts`.

---

## 7. Testes e build

```
# Backend (no Windows, troque ./mvnw por .\mvnw.cmd)
cd backend
./mvnw test

# Frontend (os testes abrem o Google Chrome)
cd frontend
npm test
npm run build
```

---

## 8. Parar e recomeçar

- **Parar:** `Ctrl+C` nas janelas do backend e do frontend, depois `docker compose stop`.
- **Voltar a demonstração ao estado inicial (Windows):** `.\reset-demo.ps1`. Ele
  **apaga** os dados locais; leia a saída antes de confirmar.
- **Backup e restauração:** `backup.ps1` e `restaurar.ps1` (ou as versões `.sh`). O
  banco e a pasta de arquivos são salvos sempre juntos.

---

## 9. Problemas comuns

| Sintoma | O que fazer |
|---|---|
| Backend não sobe e cita `JORNADA_JWT_SEGREDO` | criar o `backend/.env` (seção 4.2) |
| Backend não conecta no banco | conferir se o Docker Desktop está aberto e se `docker compose ps` mostra `healthy` |
| Porta 5432 ocupada | nada a fazer: o container usa a porta 5433 justamente para não conflitar |
| `mvnw` falha no Git Bash (Windows) | rodar `.\mvnw.cmd` no PowerShell |
| Trilha sem nenhuma fase, ou login recusado | subir o backend com os perfis `local,demo` |
| Frontend abre, mas nada carrega | conferir se o backend está no ar em `http://localhost:8080` |
| Usuário esqueceu a senha | não há recuperação por e-mail nesta versão; ver a seção 8.1 do manual de implantação |

---

## 10. Limitações conhecidas

Esta versão foi preparada para rodar localmente. Para implantar em um servidor, é
preciso antes:

1. carregar o catálogo das fases fora do perfil `local`;
2. ter uma forma de cadastrar as contas reais de professor;
3. tornar o endereço da API do frontend configurável no build.

O passo a passo de implantação em servidor (HTTPS, variáveis de ambiente, backup) está
no manual de implantação.

---

## 11. Mais documentação

- `docs/manual-de-implantacao.md` — instalação detalhada, backup e implantação em servidor
- `docs/manual/manual-do-usuario.md` — uso do sistema por alunos e professores
- `docs/requisitos.md` — requisitos funcionais e não funcionais
- `docs/decisoes/` — registros de decisões de arquitetura (ADRs)
