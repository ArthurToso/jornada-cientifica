# Jornada Científica

Plataforma web gamificada para apoiar estudantes de graduação na escrita de artigos científicos, desenvolvida como TCC em TADS/UFPR.

A experiência é organizada como uma jornada em fases. O aluno recebe orientação, pode assistir ao trecho da fase no vídeo narrativo da jornada, produz conteúdo acadêmico e recebe avaliação humana do professor. A gamificação acompanha a evolução com XP, níveis e emblemas, mas **não substitui a avaliação do professor**.

## Stack

### Backend

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Spring Security + JWT
- Bean Validation
- PostgreSQL 16
- Flyway
- Maven

### Frontend

- Angular 20 standalone
- TypeScript 5.9
- Bootstrap 5
- Quill 2 / ngx-quill
- RxJS

### Ambiente local

- Docker Compose para PostgreSQL
- filesystem local para conteúdo de arquivos, conforme ADR-003
- perfis Spring `local` e `demo` para desenvolvimento e demonstração

## Arquitetura

O backend é organizado como **monólito modular**. Os módulos de negócio são separados por pacote e preservam fronteiras explícitas.

Módulos atuais/principais:

- `identidade`
- `turma`
- `jornada`
- `submissao`
- `arquivo`
- `gamificacao`
- `artigo`
- `biblioteca`
- `comunidade`

Regras centrais da arquitetura:

- módulos não importam `dominio`, `infra` ou `aplicacao` de outro módulo;
- comunicação síncrona entre módulos passa por Facades públicas;
- comunicação assíncrona usa eventos Spring;
- não existem foreign keys entre tabelas de módulos diferentes;
- referências externas ao módulo são UUIDs opacos;
- schema é evoluído exclusivamente por migrations Flyway.

A decisão completa é registrada nos ADRs em [`docs/decisoes`](docs/decisoes).

## Regras de domínio importantes

- Submissões são imutáveis e versionadas.
- Uma nova tentativa nunca sobrescreve uma produção anterior.
- Feedback pertence à versão específica avaliada.
- Uma etapa já aprovada pode receber nova versão e voltar para análise sem remover XP já concedido.
- O valor atual de uma etapa é obtido pela regra de **valor do momento** centralizada no domínio de submissão.
- Conteúdo pedagógico das fases deve ser configurável em banco.
- Professor só avalia ou baixa produções de alunos sob sua responsabilidade.
- Toda avaliação de produção científica é humana.

## Como executar no Windows

O caminho mais simples é usar o script de desenvolvimento da raiz:

```powershell
.\subir.ps1
```

O script:

1. valida as dependências necessárias;
2. cria `backend/.env` a partir de `.env.example` caso ainda não exista;
3. instala dependências do frontend na primeira execução;
4. sobe o PostgreSQL via Docker Compose;
5. sobe o backend com os perfis `local,demo`;
6. sobe o Angular em modo de desenvolvimento.

Ele também mostra no terminal os usuários de demonstração disponíveis no perfil `demo`.

Para recriar o estado de demonstração do zero, use:

```powershell
.\reset-demo.ps1
```

> O reset é destrutivo para os dados locais de demonstração. Leia a saída do script antes de confirmar a operação.

## Como executar manualmente

### 1. Banco

Na raiz do repositório:

```bash
docker compose up -d
```

O PostgreSQL fica disponível em `localhost:5433` e o backend usa o banco `jornada_cientifica` no perfil local.

### 2. Configuração do backend

Copie o arquivo de exemplo:

```bash
cd backend
cp .env.example .env
```

No Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

O `.env` é local e não deve ser versionado.

### 3. Backend

Linux/macOS:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local,demo
```

Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=local,demo'
```

A API sobe em:

```text
http://localhost:8080
```

### 4. Frontend

```bash
cd frontend
npm install
npm start
```

A aplicação sobe em:

```text
http://localhost:4200
```

## Testes e build

Backend:

```bash
cd backend
./mvnw test
./mvnw verify
```

Frontend:

```bash
cd frontend
npm test
npm run build
```

No Windows, troque `./mvnw` por `.\mvnw.cmd`.

## Documentação

O mapa completo está em [`docs/README.md`](docs/README.md).

Principais documentos:

- [`docs/requisitos.md`](docs/requisitos.md) — requisitos sustentados pelo comportamento/código documentado;
- `docs/requisitos-originais-v1.1.md` — especificação histórica original;
- [`docs/estado-da-implementacao.md`](docs/estado-da-implementacao.md) — retrato do estado da implementação;
- `docs/modelagem-inicial.md` — diagramas e modelagem histórica;
- `docs/prototipos/INVENTARIO.md` — inventário dos protótipos de UX;
- [`docs/decisoes`](docs/decisoes) — Architecture Decision Records;
- `docs/backlog-retroativo.md` — sequência canônica das issues `JCxxxx`;
- [`CLAUDE.md`](CLAUDE.md) e `AGENTS.md` — regras operacionais para agentes e manutenção assistida.

Alguns desses arquivos podem estar em PRs documentais separados durante a reconstrução histórica do projeto. Depois de todos os PRs serem integrados, os caminhos acima formam o conjunto canônico de documentação.

## Como interpretar fontes que divergem

O projeto evoluiu durante o TCC. Por isso, documentos antigos podem representar decisões que foram substituídas depois.

Use esta leitura:

- **requisitos originais**: o que foi especificado inicialmente;
- **modelagem/protótipos**: intenção inicial de domínio e UX;
- **ADRs**: decisões técnicas adotadas durante a evolução;
- **código, testes e migrations**: comportamento efetivamente implementado;
- **backlog retroativo**: reconstrução rastreável do trabalho realizado e pendente.

Uma divergência entre essas fontes deve ser tratada como evolução histórica, e não apagada silenciosamente.

## Backlog

As issues usam identificadores funcionais sequenciais independentes do número interno do GitHub:

```text
JC0001 — Visão do produto, atores e objetivos da Jornada Científica
JC0012 — Submissões versionadas e histórico de produções
JC0036 — Missões interativas com RPG Paper Maker (substituída pela JC0131, vídeo narrativo)
```

O identificador `JCxxxx` é estável. Títulos descrevem funcionalidades, capacidades, decisões ou entregas — não nomes de commit.

## Status geral

Já existem fluxos implementados para identidade/autenticação, turmas, jornada, submissões, arquivos, gamificação e as duas primeiras fases. Entre as capacidades ainda em backlog estão a missão da fase (hoje um vídeo narrativo, ADR-017), Fases 3–5, artigo final, Biblioteca, Comunidade, configurações de conta e validações não funcionais.

Para o retrato detalhado, consulte `docs/estado-da-implementacao.md` e as issues `JCxxxx`.