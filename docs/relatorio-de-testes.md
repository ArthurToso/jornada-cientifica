# Relatório de Testes — Jornada Científica

**Data da execução:** 03/11/2026
**Commit medido:** `da0c740` (`main`, depois das correções JC0125 e JC0126)
**Ambiente:** Windows 11, Java 21.0.6, Spring Boot 3.5.16, Angular 20.3, Chrome Headless 156

---

## 1. Resumo

| Suíte | Testes | Passaram | Falharam | Ignorados | Tempo | Cobertura de linhas |
|---|---:|---:|---:|---:|---:|---:|
| Backend (JUnit 5) | 623 | 623 | 0 | 0 | 24,3 s | 74,0 % |
| Frontend (Jasmine + Karma) | 316 | 316 | 0 | 0 | 2,7 s | 67,1 % |
| **Total** | **939** | **939** | **0** | **0** | | |

Todos os testes automatizados passaram. A verificação manual de 27/10/2026 (seção 6)
encontrou dois defeitos de tela que os testes automatizados não pegaram: **JC0125 (#219)**
e **JC0126 (#220)**. Os dois foram corrigidos, com testes novos, e conferidos de novo no
sistema.

---

## 2. Estratégia

A estratégia segue o CLAUDE.md §6: **cada camada é testada do jeito mais barato que ainda
prova a regra**.

| Nível | O que testa | Ferramentas | Spring sobe? | Banco? |
|---|---|---|---|---|
| Unitário de domínio | Entidades, value objects e regras de negócio (`dominio/`) | JUnit 5 + AssertJ | Não | Não |
| Serviço | Casos de uso (`aplicacao/`), com repositórios e Facades de outros módulos simulados | JUnit 5 + Mockito | Não | Não |
| Controller | Rota, papel exigido, validação de entrada e formato da resposta (RFC 7807) | `@WebMvcTest` + MockMvc, serviço simulado | Só a camada web | Não |
| Arquitetura | Fronteira de módulo (quem pode importar quem) | Leitura dos imports no teste | Não | Não |
| Frontend | Componentes, páginas, serviços HTTP e guards | Jasmine + Karma, `HttpTestingController` | — | Não |
| Ponta a ponta | Fluxo completo contra o backend real | Roteiros Python por issue (não versionados) e conferência no navegador | Sim | Sim |

Nenhum teste automatizado depende de Postgres. Por isso a suíte roda em qualquer máquina
com Java e Node, sem Docker. O que só o banco garante (CHECKs, UNIQUEs e FKs dentro do
módulo) é conferido pelo Flyway com `ddl-auto: validate` ao subir a aplicação, e pelos
roteiros ponta a ponta.

---

## 3. Backend

### 3.1 Por tipo

| Tipo | Classes de teste | Testes |
|---|---:|---:|
| Unitário de domínio | 33 | 215 |
| Serviço (Mockito) | 36 | 287 |
| Controller (`@WebMvcTest`) | 16 | 121 |
| **Total** | **85** | **623** |

O teste de arquitetura (`TurmaSemDependenciasTest`) aparece na linha de domínio.

### 3.2 Por módulo

| Módulo | Classes | Testes | Linhas cobertas | Ramos cobertos |
|---|---:|---:|---:|---:|
| `comunidade` | 6 | 90 | 97,1 % | 89,1 % |
| `notificacao` | 8 | 35 | 97,3 % | 100 % |
| `biblioteca` | 3 | 30 | 87,3 % | 62,5 % |
| `arquivo` | 6 | 46 | 85,6 % | 91,4 % |
| `artigo` | 9 | 30 | 79,1 % | 66,5 % |
| `gamificacao` | 14 | 94 | 76,3 % | 72,3 % |
| `identidade` | 8 | 70 | 76,0 % | 77,8 % |
| `comum` | 1 | 8 | 74,0 % | 100 % |
| `submissao` | 9 | 90 | 72,9 % | 71,7 % |
| `turma` | 6 | 41 | 57,7 % | 47,1 % |
| `jornada` | 15 | 89 | 54,3 % | 53,2 % |
| **Total** | **85** | **623** | **74,0 %** (2.964 / 4.003) | **69,6 %** |

### 3.3 Por camada

| Camada | Linhas cobertas | Ramos cobertos |
|---|---:|---:|
| `dominio` | 89,4 % | 85,7 % |
| `aplicacao` | 72,0 % | 63,4 % |
| `api` | 70,3 % | 57,1 % |
| `infra` | 46,2 % | 25,0 % |

O domínio é a camada mais coberta, e é nela que moram as regras da seção 4. A `infra` tem
cobertura baixa porque reúne os repositórios Spring Data, que não têm código próprio, e os
seeds de demonstração.

### 3.4 Como a cobertura foi medida

O `pom.xml` não tem plugin de cobertura. A medição usou o JaCoCo 0.8.12 chamado só na
linha de comando, sem alterar o projeto:

```powershell
cd backend
.\mvnw.cmd org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report
# relatório em backend/target/site/jacoco/index.html
```

No frontend, a cobertura vem do `karma-coverage`, que já é dependência do projeto:

```powershell
cd frontend
npx ng test --watch=false --browsers=ChromeHeadless --code-coverage
# relatório em frontend/coverage/
```

---

## 4. Regras de domínio invioláveis e os testes que as provam

O CLAUDE.md §2 exige teste explícito para cada regra de domínio inviolável.

| Regra | Testes |
|---|---|
| **1. Submissão é imutável.** Nova tentativa é uma nova linha | `SubmissaoServiceTest.deveComecarComNumeroVersaoUmQuandoNaoHaSubmissaoAnterior`, `deveIncrementarNumeroVersaoAPartirDaUltimaSubmissao`, `reenvioDeArquivosDeveCriarNovaVersaoEAvisarAJornada`, `artigoFinalNaoMexeNasEtapasDeOrigem` |
| **2. Histórico é permanente** | `SubmissaoServiceTest.listarHistoricoDeveDelegarParaORepositoryOrdenadoPorVersaoDecrescente` |
| **3. Aprovação reversível; o XP fica** | `ProgressoEtapaTest.reenvioAposAprovadaDeveVoltarParaEmAnaliseSemAlterarXpJaConcedido`, `reaprovacaoNaoDeveContarComoPrimeiraAprovacaoDeNovo`; `ConcessaoDeXpServiceTest.naoDeveCreditarXpDeNovoAoReaprovarEtapaJaAprovada`, `deveManterOTotalDeXpAposUmaReaprovacao`, `reaprovacaoNaoPublicaEvento` |
| **4. Valor do momento** | `SubmissaoServiceTest.valorDoMomentoDeveSerAAprovadaMaisRecenteQuandoExisteAlguma`, `valorDoMomentoDeveCairParaAMaisRecenteEnviadaQuandoNenhumaFoiAprovada`, `valorDoMomentoDeveSerVazioQuandoNaoHaNenhumaSubmissao` |
| **5. Conteúdo das fases no banco** | `SeedCatalogoLocalTest`, `CatalogoDeFasesServiceTest` (as fases são lidas do banco; nenhuma etapa está escrita no código das telas) |
| **6. Todo endpoint verifica o papel** | 18 casos `isForbidden()` em 11 classes de controller e casos `isUnauthorized()` (sem token) em 13 classes de teste; `VerificacaoVinculoProfessorAlunoTest`, `AvaliacaoServiceTest.filaDePendentesSoTrazAlunosDasTurmasDoProfessor`, `detalheRecusaSubmissaoDeAlunoDeOutraTurma`; `SubmissaoServiceTest.deveRejeitarArquivoEnviadoPorOutroAluno`, `recusaCitacaoDeOutroAlunoAntesDeGravarVersao` |

O diagrama de estados (CLAUDE.md §10) está coberto por inteiro em `ProgressoEtapaTest`. São
11 testes, um por transição permitida e um por transição recusada.

**Limite conhecido:** as regras 1 e 2 são garantidas pela estrutura do código: `Submissao`
não tem setter e nenhuma rota apaga submissão ou feedback. Os testes provam o comportamento
esperado (cada envio gera uma versão nova). Nenhum teste tenta alterar uma linha antiga para
provar que isso falha.

---

## 5. Frontend

### 5.1 Por pasta

| Pasta | Arquivos `.spec.ts` | Testes |
|---|---:|---:|
| `paginas/` | 26 | 207 |
| `compartilhado/` (componentes reutilizáveis) | 17 | 64 |
| `nucleo/` (serviços HTTP, autenticação) | 9 | 32 |
| `layout/` | 2 | 12 |
| raiz (`app.spec.ts`) | 1 | 1 |
| **Total** | **55** | **316** |

### 5.2 Cobertura

| Métrica | Cobertura |
|---|---:|
| Instruções | 67,3 % (2.295 / 3.411) |
| Linhas | 67,1 % (2.154 / 3.210) |
| Funções | 60,3 % (533 / 884) |
| Ramos | 51,6 % (464 / 900) |

### 5.3 Arquivos sem spec

Destes, os que têm lógica e mereceriam teste:

- **Telas:** `login`, `mapa-trilha`, `historico-etapa`, `minha-turma`, `sem-turma`,
  `publicar-orientacao`, `foto-de-perfil`.
- **Autenticação:** `papel-guard.ts` e `token-interceptor.ts`.
- **Serviços HTTP:** `jornada`, `submissao`, `avaliacao`, `turma`, `orientacao`, `arquivo`,
  `beneficio`, `figura`, `gamificacao`, `whatsapp`, `fase-apresentacao`.

Os serviços HTTP sem spec são exercitados indiretamente pelos specs das telas, que
simulam as respostas com `HttpTestingController`.

---

## 6. Verificação manual e ponta a ponta

Além da suíte automatizada, cada issue entregue foi conferida de ponta a ponta contra o
backend real, com roteiros Python que fazem as chamadas HTTP como aluno e como professor.
As telas foram conferidas no navegador com o roteiro da conferência visual. Esses roteiros
ficaram fora do repositório e não entram nos números acima.

Em 27/10/2026, ao capturar as 24 telas do manual do usuário, o fluxo completo foi
percorrido com a aluna de demonstração Marina Souza: as 5 fases, com aprovação da
professora em cada etapa, até a edição final. Esse passeio encontrou dois defeitos:

| Issue | Defeito | Por que os testes não pegaram | Correção |
|---|---|---|---|
| **JC0125 (#219)** | O contador do `jc-editor-rico` fica em 0 quando o texto vem carregado. Na edição final, isso trava o botão **Enviar artigo final** até o aluno digitar algo em cada seção. | `editor-rico.spec` testa citações e a barra de formatação, mas não o contador. As telas que usam o editor também não verificam o contador com texto carregado. | PR #222. O ngx-quill põe o texto inicial com origem `'silent'`, que não dispara `text-change`; o editor agora conta também ao ser criado. Testes novos em `editor-rico.spec` e `edicao-final.spec`. |
| **JC0126 (#220)** | A exportação LaTeX (`GET /api/artigo/exportacao`) existe e tem teste no backend, mas nenhuma tela a chama. | O backend está testado (`ArtigoControllerTest`, `ExportacaoArtigoServiceTest`). Falta um teste que liga requisito → tela. | PR #223. Botão **Exportar para o Overleaf (.zip)** no preview da Fase 5. Testes novos em `artigo-service.spec` e `preview-artigo.spec`. |

Em 03/11/2026, as telas `06-escrita`, `10-edicao-final` e `11-preview-do-artigo` do manual
foram capturadas de novo: o contador mostra o tamanho do texto carregado em todas as
seções, e o botão de exportar baixa o `.zip`. O RF86 voltou para ✅ em `requisitos.md`.

A conferência do `.zip` mostrou um ponto que não é defeito de tela: o `artigo.tex` usa a
classe `article` comum e o pacote não traz o estilo da SBC, ao contrário do que prevê o
ADR-001 (ainda *proposto*) e a HU25. Fica registrado como pendência na seção 7.

---

## 7. Lacunas e próximos passos

1. **Template SBC na exportação:** o `.zip` usa a classe `article` e não traz o estilo
   da SBC (seção 6). Falta decidir se o pacote passa a usar o template.
2. **Controllers sem `@WebMvcTest`:** `SubmissaoController` (envio e histórico do aluno)
   e `ProfessorOrientacaoController`. O serviço por trás de cada um está testado, mas a
   rota, o papel exigido e a validação de entrada não estão.
3. **Serviços sem teste:** `TrilhaService` (mapa da trilha), `ConquistasService`,
   `OrientacaoService` e `HistoricoSubmissaoService`, todos com 0 % de linhas cobertas.
   `TurmaService` está com 15 %. São os pontos que mais derrubam a cobertura de `jornada`
   e `turma`.
4. **Guard e interceptor de autenticação** no frontend não têm spec.
5. **Testes de integração com Postgres** (Testcontainers) cobririam CHECKs e UNIQUEs que hoje
   só o Flyway e os roteiros manuais exercitam. Isso exigiria uma dependência nova e não foi
   feito.

---

## 8. Como reproduzir

```powershell
# Backend: 623 testes
cd backend
.\mvnw.cmd test

# Frontend: 316 testes
cd frontend
npx ng test --watch=false --browsers=ChromeHeadless
```

O resultado de cada classe do backend fica em `backend/target/surefire-reports/`.
