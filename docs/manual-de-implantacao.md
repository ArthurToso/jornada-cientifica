# Manual de Implantação — Jornada Científica

Como colocar a plataforma para rodar: primeiro numa máquina de desenvolvimento ou de
demonstração (seções 2 a 6), depois o que falta decidir e fazer para um servidor
(seção 7).

| | |
|---|---|
| **Versão** | 1.0, 27/10/2026 |
| **Vale para** | o código da branch `main` a partir de 27/10/2026 |
| **Comandos** | Windows (PowerShell), com o equivalente em Linux/macOS quando muda |

---

## 1. O que compõe o sistema

| Peça | O que é | Onde fica |
|---|---|---|
| Banco | PostgreSQL 16, num container Docker | porta 5433 da máquina, banco `jornada_cientifica` |
| Backend | aplicação Spring Boot (Java 21), um único processo | porta 8080, API em `/api` |
| Frontend | aplicação Angular, servida pelo `ng serve` em desenvolvimento | porta 4200 |
| Arquivos | PDFs, anexos e fotos enviados pelos usuários | pasta `backend/dados/arquivos` (o banco guarda só o caminho, ADR-003) |

O diagrama em `docs/diagramas/png/arquitetura-1-visao-geral.png` mostra como as peças
se ligam. O schema do banco é criado e atualizado sozinho pelo Flyway quando o backend
sobe; não há script SQL para rodar à mão.

---

## 2. Pré-requisitos

| Ferramenta | Versão | Para quê |
|---|---|---|
| Git | qualquer recente | baixar o código |
| Docker Desktop | qualquer recente, **aberto** antes de começar | rodar o PostgreSQL |
| Java (JDK) | 21 | rodar o backend |
| Node.js | 20.19 ou mais novo, 22.12 ou mais novo, ou 24 (exigência do Angular 20) | rodar o frontend |
| Maven e Angular CLI | qualquer recente | **só para o script da seção 3**, que chama `mvn` e `ng` direto. O passo a passo da seção 4 dispensa os dois: usa o `mvnw` do projeto e o `npm start` |

```powershell
git clone https://github.com/ArthurToso/jornada-cientifica.git
cd jornada-cientifica
```

---

## 3. Subir tudo com um comando (Windows)

Na raiz do repositório:

```powershell
.\subir.ps1
```

O script:

1. confere se Docker, Maven, Node e Angular CLI estão instalados (para instalar a CLI: `npm install -g @angular/cli`);
2. cria `backend/.env` a partir de `backend/.env.example`, se ainda não existir;
3. roda `npm install` no frontend na primeira vez (demora alguns minutos);
4. sobe o PostgreSQL e espera ele ficar pronto;
5. sobe o backend com os perfis `local,demo`;
6. sobe o frontend.

Quando terminar, abra **http://localhost:4200**. Para parar: `Ctrl+C` nas duas janelas
e depois `docker compose stop`.

### Usuários de demonstração

Com os perfis `local,demo`, estas contas são criadas na primeira subida. A senha de
todas é `senha123`.

| E-mail | Papel |
|---|---|
| `profa@ufpr.br` | Professor (com turma e alunos de demonstração) |
| `professor@ufpr.br` | Professor |
| `aluno1@ufpr.br`, `aluno2@ufpr.br`, `aluno3@ufpr.br` | Aluno |

Para voltar a demonstração ao estado inicial, use `.\reset-demo.ps1`. Ele **apaga** os
dados locais; leia a saída antes de confirmar.

---

## 4. Subir passo a passo

Útil quando o script falha, ou fora do Windows.

### 4.1 Banco

```powershell
docker compose up -d
```

Confira com `docker compose ps`: o serviço `postgres` precisa aparecer como `healthy`.

### 4.2 Configuração do backend

```powershell
Copy-Item backend\.env.example backend\.env      # Linux/macOS: cp backend/.env.example backend/.env
```

O `.env` guarda o segredo que assina os tokens de login (`JORNADA_JWT_SEGREDO`). Ele
não vai para o repositório. Sem esse arquivo o backend **se recusa a subir**: não
existe valor padrão, de propósito.

### 4.3 Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local,demo'
# Linux/macOS: ./mvnw spring-boot:run -Dspring-boot.run.profiles=local,demo
```

Na primeira subida, o Flyway cria todas as tabelas. O backend está pronto quando o log
mostra `Started JornadaCientificaApplication`.

### 4.4 Frontend

Em outro terminal:

```powershell
cd frontend
npm install
npm start
```

---

## 5. Configuração

| Propriedade | Para quê | Valor local | Onde está |
|---|---|---|---|
| `spring.datasource.url`, `username`, `password` | conexão com o banco | `jdbc:postgresql://localhost:5433/jornada_cientifica`, `jornada`, `jornada` | `application-local.yml` |
| `jornada.jwt.segredo` | segredo que assina os tokens de login | vem de `JORNADA_JWT_SEGREDO`, no `backend/.env` | `application-local.yml` |
| `jornada.jwt.expiracao-minutos` | validade do login | 120 | `application-local.yml` |
| `jornada.arquivos.diretorio` | pasta dos arquivos enviados | `./dados/arquivos` | `application-local.yml` |
| `jornada.cors.origens` | endereço do frontend que pode chamar a API | `http://localhost:4200` | `application.yml` |
| `spring.servlet.multipart.max-file-size` | tamanho máximo de arquivo (RNF06) | 50MB | `application.yml` |

O Spring aceita sobrescrever qualquer uma por variável de ambiente, trocando ponto e
hífen por sublinhado e usando maiúsculas: `SPRING_DATASOURCE_URL`,
`JORNADA_ARQUIVOS_DIRETORIO`, `JORNADA_CORS_ORIGENS` e assim por diante.

### Perfis

| Perfil | O que liga |
|---|---|
| `local` | a configuração da tabela acima, o catálogo das 5 fases e suas etapas, e as contas `professor@ufpr.br`, `aluno1` e `aluno2` |
| `demo` | (junto com `local`) a professora `profa@ufpr.br`, uma turma, orientações e submissões de exemplo |

---

## 6. Backup e restauração

Banco e pasta de arquivos andam **sempre juntos**. Um backup só do banco volta com
todas as submissões e nenhum PDF que abra (ADR-003). Os scripts da raiz cuidam disso:

| Script | O que faz |
|---|---|
| `.\backup.ps1` | grava em `backups\<data_hora>\` o dump do banco, a pasta de arquivos compactada e um manifesto com contagens e hashes. Recusa rodar com o backend no ar, para as duas partes saírem do mesmo instante. |
| `.\restaurar.ps1 -Backup backups\<data_hora>` | confere o backup, exige o backend parado, pede para digitar `RESTAURAR`, tira um backup do estado atual e só então troca banco e arquivos. |
| `.\verificar-arquivos.ps1` | compara banco e pasta e aponta arquivo faltando, com tamanho diferente ou órfão. Só lê. |

Cada um tem a versão `.sh` para Linux/macOS. A pasta `backups/` não vai para o
repositório: ela contém dados pessoais dos alunos.

O ADR-003 exige **cópia dupla**: guarde cada backup também fora da máquina (disco
externo ou nuvem da instituição).

---

## 7. Implantação em servidor (a definir)

Onde o sistema vai rodar para a banca e depois dela ainda não foi decidido. Pode ser
um servidor da UFPR, uma nuvem ou uma máquina própria. O código foi preparado para
rodar localmente; esta seção lista o que muda num servidor.

### 7.1 Pendências que impedem subir em servidor hoje

Estas três precisam de mudança no código antes da implantação:

1. **Catálogo das fases.** As 5 fases e suas etapas só são criadas pelo perfil
   `local` (`SeedCatalogoLocal`). Num servidor sem esse perfil, a trilha aparece vazia.
   É preciso uma carga do catálogo que valha em qualquer ambiente, por migration ou
   por uma carga de produção.
2. **Contas de professor.** O cadastro público cria só alunos (RN18), e as contas de
   professor só existem nas cargas dos perfis `local` e `demo`. É preciso uma forma de
   cadastrar os professores reais.
3. **Endereço da API no frontend.** O frontend chama `http://localhost:8080/api`, fixo
   em `frontend/src/app/nucleo/api.ts`. Num servidor, esse endereço precisa vir da
   configuração do build.

### 7.2 Passos de uma implantação

Depois de resolvidas as pendências:

1. **Banco.** PostgreSQL 16 com usuário e senha próprios, nunca os do
   `docker-compose.yml`. O volume de dados precisa ser persistente.
2. **Backend.** Gerar o pacote com `.\mvnw.cmd package` (sai em `backend/target/*.jar`)
   e rodar com `java -jar`, passando por variável de ambiente:
   - `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`;
   - `JORNADA_JWT_SEGREDO`: um valor longo e aleatório, diferente do de desenvolvimento;
   - `JORNADA_JWT_EXPIRACAO_MINUTOS`;
   - `JORNADA_ARQUIVOS_DIRETORIO`: uma pasta em **disco persistente**, fora da pasta da aplicação;
   - `JORNADA_CORS_ORIGENS`: o endereço público do frontend.
3. **Frontend.** Gerar com `npm run build` e servir a pasta
   `frontend/dist/frontend/browser` por um servidor web (Nginx, Apache ou o serviço de
   arquivos estáticos da nuvem escolhida).
4. **HTTPS (RNF09).** Colocar um proxy reverso com certificado (por exemplo, Nginx com
   Let's Encrypt) na frente do frontend e da API. O backend continua em HTTP na rede
   interna.
5. **Backup.** Agendar o `backup.sh` com o serviço parado ou fora do horário de uso, e
   copiar cada backup para fora do servidor (ADR-003).
6. **Conferência.** Entrar com um professor e um aluno, enviar uma produção e
   avaliá-la, e rodar `verificar-arquivos.sh`.

---

## 8. Problemas comuns

| Sintoma | Causa provável | O que fazer |
|---|---|---|
| Backend não sobe e cita `JORNADA_JWT_SEGREDO` | falta o `backend/.env` | copiar o `.env.example` (seção 4.2) |
| Backend não conecta no banco | container parado ou ainda subindo | `docker compose ps`; esperar o `healthy` |
| Porta 5432 ocupada | Postgres instalado no Windows | nada: o container usa a 5433 justamente por isso |
| `mvnw` falha no Git Bash | o wrapper do Maven no Windows funciona no PowerShell | rodar `.\mvnw.cmd` no PowerShell |
| Trilha sem nenhuma fase | backend subiu sem o perfil `local` | subir com `local,demo` (ou ver a seção 7.1) |
| Frontend abre, mas nada carrega | backend fora do ar ou em outra porta | conferir `http://localhost:8080` e o log do backend |
| PDF não abre depois de restaurar | banco e pasta de arquivos de backups diferentes | rodar `.\verificar-arquivos.ps1` e restaurar o par completo |
| Usuário esqueceu a senha | esta versão não tem recuperação por e-mail (RF03 fora do escopo) | redefinir pelo banco (seção 8.1) |

### 8.1 Redefinir a senha de um usuário

A recuperação de senha por e-mail ficou fora do escopo desta versão (`requisitos.md`,
seção 1.5). Quando alguém esquece a senha, quem administra o sistema define uma senha
provisória direto no banco, e a pessoa a troca em **Configurações** depois de entrar.

A senha não é guardada em texto: a coluna `senha_hash` de `idt_usuario` tem o hash
BCrypt, o mesmo formato que o backend gera. O hash sai da extensão `pgcrypto`, que já
vem no Postgres do container. Ela é criada e apagada dentro da mesma transação, então o
banco termina sem nada a mais além da senha nova.

```powershell
docker exec -it jornada-postgres psql -U jornada -d jornada_cientifica
```

```sql
BEGIN;
CREATE EXTENSION pgcrypto;
UPDATE idt_usuario
   SET senha_hash = crypt('SenhaProvisoria123', gen_salt('bf', 10))
 WHERE email_institucional = 'aluno@ufpr.br';
-- tem de responder UPDATE 1; se vier UPDATE 0, o e-mail está errado: rode ROLLBACK;
DROP EXTENSION pgcrypto;
COMMIT;
```

- Troque o e-mail e a senha provisória antes de rodar.
- Passe a senha provisória à pessoa por um canal privado e peça que ela a troque em
  **Configurações → Alterar senha** logo no primeiro acesso.
- Isso não fere as regras de domínio: a proibição de alterar dados vale para submissões e
  feedbacks, não para a senha de um usuário.
- Se `CREATE EXTENSION` responder que a extensão já existe, alguém a instalou antes: tire
  as linhas `CREATE EXTENSION` e `DROP EXTENSION` e rode o resto.
