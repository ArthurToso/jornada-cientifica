# Modelo de dados — Jornada Científica

Retrato do banco **como ele está**, extraído do PostgreSQL com todas as migrations
aplicadas (até a `V51`). São 28 tabelas em 10 módulos. A seção 5 diz como regenerar
este documento quando o schema mudar.

Para o texto do TCC, os mesmos dados estão desenhados no draw.io, prontos para exportar como
figura:

- `diagramas/modelo-conceitual.drawio`: modelo conceitual (notação de Chen/Heuser, como no
  brModelo), em quatro visões por assunto.
- `diagramas/modelo-logico.drawio`: modelo lógico, com uma visão geral dos módulos e uma página
  por grupo de módulos.

Como ler os diagramas deste arquivo:

- Cada módulo prefixa as suas tabelas (`sub_`, `jrn_`, `gam_`…), e cada módulo tem o
  seu diagrama na seção 3.
- **Linha contínua** é foreign key de verdade. Toda FK do banco liga duas tabelas do
  **mesmo** módulo.
- Uma coluna que aponta para tabela de **outro** módulo aparece só como atributo, com o
  destino no comentário (`→ idt_usuario`). Ela guarda o UUID, sem foreign key, e quem
  precisa do dado resolve pela Facade do módulo dono (ADR-007, `CLAUDE.md` §5).

---

## 1. A regra que o modelo prova: nenhuma FK cruza módulo

O banco tem 12 foreign keys. Todas ficam dentro de um módulo:

| Módulo | Foreign keys |
|---|---|
| `jornada` | `jrn_etapa → jrn_fase`, `jrn_orientacao → jrn_fase`, `jrn_orientacao_anexo → jrn_orientacao`, `jrn_progresso_etapa → jrn_jornada`, `jrn_progresso_etapa → jrn_etapa` |
| `submissao` | `sub_feedback → sub_submissao`, `sub_submissao_arquivo → sub_submissao` |
| `gamificacao` | `gam_beneficio_concedido → gam_beneficio`, `gam_uso_de_beneficio → gam_beneficio_concedido`, `gam_emblema_conquistado → gam_emblema` |
| `turma` | `trm_matricula → trm_turma` |
| `comunidade` | `com_comentario → com_postagem` |

Consequência prática: o banco não impede que uma submissão aponte para uma etapa que
não existe. Quem garante isso é o código, que consulta a `JornadaFacade` antes de gravar.
É o preço da separação: cada módulo pode mudar as próprias tabelas sem quebrar as dos
outros, e um módulo poderia sair para um serviço próprio sem desfazer constraints.

---

## 2. Visão geral: quem guarda o id de quem

Cada seta tracejada quer dizer "este módulo guarda o UUID de uma tabela daquele". Não é
dependência de código: a `identidade` guarda o id da foto, mas não chama o módulo
`arquivo` (quem avisa é o `arquivo`, ADR-013).

Quase todos os módulos guardam id de usuário (`idt_usuario`). Essas setas ficaram de fora
para o desenho continuar legível.

```mermaid
flowchart LR
    subgraph identidade
        idt_usuario
    end
    subgraph arquivo
        arq_arquivo
    end
    subgraph turma
        trm_turma
        trm_matricula
    end
    subgraph jornada
        jrn_fase
        jrn_etapa
        jrn_orientacao
        jrn_orientacao_anexo
        jrn_jornada
        jrn_progresso_etapa
    end
    subgraph submissao
        sub_submissao
        sub_feedback
        sub_submissao_arquivo
    end
    subgraph gamificacao
        gam_credito_xp
        gam_pontuacao
        gam_nivel
        gam_emblema
        gam_emblema_conquistado
        gam_beneficio
        gam_beneficio_concedido
        gam_uso_de_beneficio
        gam_trecho_da_frase
    end
    subgraph artigo
        art_referencia
        art_figura
    end
    subgraph biblioteca
        bib_material
    end
    subgraph comunidade
        com_postagem
        com_comentario
    end
    subgraph notificacao
        ntf_notificacao
    end

    idt_usuario -.-> arq_arquivo
    jrn_orientacao_anexo -.-> arq_arquivo
    sub_submissao -.-> jrn_jornada
    sub_submissao -.-> jrn_etapa
    sub_submissao_arquivo -.-> arq_arquivo
    gam_credito_xp -.-> jrn_jornada
    gam_credito_xp -.-> jrn_etapa
    gam_credito_xp -.-> jrn_fase
    gam_pontuacao -.-> jrn_jornada
    gam_emblema_conquistado -.-> jrn_jornada
    gam_beneficio -.-> jrn_fase
    gam_beneficio -.-> arq_arquivo
    gam_trecho_da_frase -.-> jrn_fase
    art_figura -.-> jrn_etapa
    art_figura -.-> arq_arquivo
    art_referencia -.-> arq_arquivo
    bib_material -.-> jrn_fase
    gam_emblema -. ordem .-> jrn_fase
    bib_material -.-> arq_arquivo
    com_postagem -.-> jrn_fase
```

A seta `ordem` é a única que não guarda UUID: `gam_emblema.criterio_fase_ordem` aponta para a
fase pelo número da ordem (`jrn_fase.ordem`).

Duas referências não cabem em uma seta só:

- `gam_credito_xp.origem_id` aponta para `jrn_etapa` ou para `jrn_fase`, conforme a
  coluna `origem` (`ETAPA` ou `FASE`).
- `ntf_notificacao.origem_id` guarda o id do registro que gerou o aviso. A tabela de
  destino depende do `tipo` da notificação.

---

## 3. Diagramas por módulo

Tipos abreviados: `varchar` (texto curto), `text` (texto longo), `timestamptz` (instante
em UTC, `Instant` no Java). `PK` é a chave primária, `FK` é foreign key, `UK` é coluna que
participa de uma restrição de unicidade.

### 3.1 `identidade`

```mermaid
erDiagram
    idt_usuario {
        uuid id PK
        varchar nome_completo
        varchar email_institucional UK
        varchar senha_hash
        varchar papel "ALUNO ou PROFESSOR"
        varchar telefone_whatsapp "opcional, formato 55DDNNNNNNNNN"
        varchar curso "opcional"
        uuid foto_arquivo_id "opcional, → arq_arquivo"
        timestamptz criado_em
    }
```

O usuário só guarda o hash da senha. O papel decide o que cada endpoint deixa ver
(regra 6 do `CLAUDE.md`).

### 3.2 `turma`

```mermaid
erDiagram
    trm_turma ||--o{ trm_matricula : "tem"
    trm_turma {
        uuid id PK
        varchar nome
        varchar codigo UK
        varchar periodo
        uuid professor_id "→ idt_usuario"
        timestamptz criada_em
    }
    trm_matricula {
        uuid id PK
        uuid turma_id FK
        uuid aluno_id "→ idt_usuario"
        varchar estado "ATIVA ou INATIVA"
        timestamptz matriculado_em
        timestamptz atualizada_em
    }
```

Um índice único parcial (`uk_trm_matricula_aluno_ativa`) garante que o aluno tem **no
máximo uma matrícula `ATIVA`**. As matrículas inativas ficam como histórico (ADR-006).

### 3.3 `jornada`

```mermaid
erDiagram
    jrn_fase ||--o{ jrn_etapa : "tem"
    jrn_fase ||--o| jrn_orientacao : "tem"
    jrn_orientacao ||--o{ jrn_orientacao_anexo : "tem"
    jrn_jornada ||--o{ jrn_progresso_etapa : "acompanha"
    jrn_etapa ||--o{ jrn_progresso_etapa : "é acompanhada em"
    jrn_fase {
        uuid id PK
        int ordem UK
        varchar nome
        text descricao
        int tempo_estimado_minutos
        int xp_conclusao
        timestamptz criado_em
    }
    jrn_etapa {
        uuid id PK
        uuid fase_id FK
        int ordem "UK com fase_id"
        varchar nome
        text enunciado
        text dicas "opcional"
        varchar tipo_producao "TEXTO_CURTO, TEXTO_RICO, ARQUIVOS ou ARTIGO_FINAL"
        int tamanho_minimo "opcional"
        int tamanho_maximo "opcional"
        int xp_conclusao
        bool obrigatoria
        timestamptz criado_em
    }
    jrn_orientacao {
        uuid id PK
        uuid fase_id FK,UK
        text texto
        timestamptz publicada_em
        timestamptz atualizada_em
    }
    jrn_orientacao_anexo {
        uuid id PK
        uuid orientacao_id FK
        uuid arquivo_id "→ arq_arquivo"
        int ordem
        timestamptz anexado_em
    }
    jrn_jornada {
        uuid id PK
        uuid aluno_id UK "→ idt_usuario"
        timestamptz iniciada_em
    }
    jrn_progresso_etapa {
        uuid id PK
        uuid jornada_id FK
        uuid etapa_id FK
        varchar estado "NAO_INICIADA, EM_ANDAMENTO, EM_ANALISE, APROVADA ou REVISAO_NECESSARIA"
        bool xp_concedido
        bigint versao_otimista
        timestamptz iniciada_em "opcional"
        timestamptz atualizada_em
    }
```

- Fases, etapas e orientações são **conteúdo configurável em banco**, não código
  (regra 5, RNF14).
- `jrn_jornada.aluno_id` é único: **um aluno, uma jornada**.
- `jrn_progresso_etapa` guarda o estado da etapa para cada aluno, e o par
  (`jornada_id`, `etapa_id`) é único. A coluna `estado` aceita só os cinco estados
  de `CLAUDE.md` §10.
- `versao_otimista` é o controle de concorrência do JPA (`@Version`): se duas
  requisições tentam mudar a mesma linha ao mesmo tempo, a segunda falha em vez de
  sobrescrever a primeira em silêncio.

### 3.4 `submissao`

```mermaid
erDiagram
    sub_submissao ||--o| sub_feedback : "recebe"
    sub_submissao ||--o{ sub_submissao_arquivo : "anexa"
    sub_submissao {
        uuid id PK
        uuid jornada_id "→ jrn_jornada"
        uuid etapa_id "→ jrn_etapa"
        int numero_versao "UK com jornada_id e etapa_id"
        varchar formato "TEXTO_CURTO, TEXTO_RICO, ARQUIVOS ou ARTIGO_FINAL"
        text conteudo "opcional; Delta do Quill no texto rico (ADR-004)"
        int tamanho_caracteres
        uuid enviada_por "→ idt_usuario"
        timestamptz enviada_em
    }
    sub_feedback {
        uuid id PK
        uuid submissao_id FK,UK
        uuid professor_id "→ idt_usuario"
        varchar decisao "APROVADO ou REVISAO_NECESSARIA"
        text comentario
        timestamptz avaliado_em
    }
    sub_submissao_arquivo {
        uuid id PK
        uuid submissao_id FK
        uuid arquivo_id "→ arq_arquivo"
        int ordem
        timestamptz anexado_em
    }
```

É aqui que moram as regras 1 e 2 do `CLAUDE.md`:

- Cada tentativa é **uma linha nova**. A unicidade de (`jornada_id`, `etapa_id`,
  `numero_versao`) impede duas versões com o mesmo número. Não existe coluna de
  "versão atual": a mais recente é a de maior `numero_versao`.
- `sub_feedback.submissao_id` é único: **cada versão recebe no máximo uma avaliação**.
  Uma revisão pedida pelo professor gera uma nova versão do aluno, nunca um segundo
  feedback na mesma.
- O banco não proíbe `UPDATE` nem `DELETE`. Quem garante que a submissão é imutável é o
  código: a entidade não tem método que altere o conteúdo, e nenhum serviço apaga
  submissão ou feedback.

### 3.5 `gamificacao`

```mermaid
erDiagram
    gam_emblema ||--o{ gam_emblema_conquistado : "é conquistado em"
    gam_beneficio ||--o{ gam_beneficio_concedido : "é concedido em"
    gam_beneficio_concedido ||--o{ gam_uso_de_beneficio : "registra uso em"
    gam_credito_xp {
        uuid id PK
        uuid jornada_id "→ jrn_jornada"
        varchar origem "ETAPA ou FASE"
        uuid origem_id "→ jrn_etapa ou jrn_fase"
        int xp "maior ou igual a 0"
        timestamptz concedido_em
    }
    gam_pontuacao {
        uuid id PK
        uuid jornada_id UK "→ jrn_jornada"
        int xp_total "maior ou igual a 0"
        int nivel_numero "número em gam_nivel, sem FK"
        bigint versao_otimista
        timestamptz atualizada_em
    }
    gam_nivel {
        uuid id PK
        int numero UK
        varchar nome
        int xp_minimo UK
        timestamptz criado_em
    }
    gam_emblema {
        uuid id PK
        varchar codigo UK
        varchar nome
        text descricao
        varchar icone
        int criterio_fase_ordem UK "ordem da fase em jrn_fase"
        int ordem_exibicao
        timestamptz criado_em
    }
    gam_emblema_conquistado {
        uuid id PK
        uuid jornada_id "→ jrn_jornada"
        uuid emblema_id FK
        timestamptz conquistado_em
    }
    gam_beneficio {
        uuid id PK
        uuid professor_id "→ idt_usuario"
        uuid fase_id "→ jrn_fase"
        varchar titulo
        text descricao
        uuid anexo_id "opcional, → arq_arquivo"
        bool ativo
        bool resgate_por_whatsapp
        timestamptz criado_em
        timestamptz atualizado_em
    }
    gam_beneficio_concedido {
        uuid id PK
        uuid beneficio_id FK
        uuid aluno_id "→ idt_usuario"
        timestamptz concedido_em
        timestamptz utilizado_em "opcional"
        uuid marcado_por "opcional, → idt_usuario"
    }
    gam_uso_de_beneficio {
        uuid id PK
        uuid concessao_id FK
        varchar acao "MARCADO ou DESFEITO"
        uuid professor_id "→ idt_usuario"
        timestamptz registrado_em
    }
    gam_trecho_da_frase {
        uuid id PK
        uuid fase_id UK "→ jrn_fase"
        varchar texto "até 40 caracteres"
        timestamptz atualizado_em
    }
```

- `gam_credito_xp` é o **livro-razão do XP** (ADR-005). A unicidade de (`jornada_id`,
  `origem`, `origem_id`) faz com que a mesma etapa ou fase **nunca credite XP duas
  vezes**, mesmo que o evento chegue de novo (RF73). Combinado com a regra 3: reaprovar
  uma etapa não gera crédito novo, e o crédito antigo não é apagado.
- `gam_pontuacao` é o total acumulado de cada jornada, uma linha por jornada.
- `gam_emblema_conquistado` tem (`jornada_id`, `emblema_id`) único, e
  `gam_beneficio_concedido` tem (`beneficio_id`, `aluno_id`) único: cada emblema e
  cada benefício são ganhos uma vez só.
- `gam_uso_de_beneficio` guarda cada marcação e cada desfazer do professor, em vez de
  só o último estado (ADR-009, RF78).
- `gam_trecho_da_frase` guarda um trecho da frase da jornada por fase (`fase_id` único),
  igual para todos os alunos (ADR-016, RF89). Não há tabela de "trecho ganho": o aluno
  ganhou o trecho quando já tem o crédito de XP da fase em `gam_credito_xp`, e vê sempre
  o texto atual.

### 3.6 `arquivo`

```mermaid
erDiagram
    arq_arquivo {
        uuid id PK
        varchar nome_original
        varchar caminho_armazenamento "caminho no disco"
        varchar tipo_conteudo
        bigint tamanho_bytes
        varchar origem "ANEXO_ORIENTACAO, PRODUCAO_ALUNO, ANEXO_BENEFICIO, MATERIAL_BIBLIOTECA ou FOTO_PERFIL"
        uuid enviado_por "→ idt_usuario"
        timestamptz enviado_em
    }
```

O banco guarda só os metadados e o caminho. Os bytes ficam no disco (ADR-003), por isso
o backup precisa copiar o banco **e** a pasta de arquivos. A coluna `origem` diz para que
o arquivo foi enviado, e é com ela que o módulo decide quem pode baixá-lo (RF74).

### 3.7 `artigo`

```mermaid
erDiagram
    art_referencia {
        uuid id PK
        uuid aluno_id "→ idt_usuario"
        varchar tipo "ARTIGO, SITE etc."
        varchar titulo
        varchar autores
        int ano "opcional"
        varchar veiculo "opcional"
        varchar doi "opcional"
        varchar url "opcional"
        uuid arquivo_id "opcional, → arq_arquivo"
        timestamptz criado_em
    }
    art_figura {
        uuid id PK
        uuid aluno_id "→ idt_usuario"
        uuid etapa_id "→ jrn_etapa"
        uuid arquivo_id "→ arq_arquivo"
        varchar legenda
        varchar fonte "opcional"
        int ordem
        timestamptz criado_em
    }
```

As referências e as figuras alimentam a exportação LaTeX (ADR-001, ADR-012). O texto
das seções não fica aqui: ele vem das submissões, e o módulo lê o **valor do momento**
de cada etapa pela `SubmissaoFacade` (regra 4).

### 3.8 `notificacao`

```mermaid
erDiagram
    ntf_notificacao {
        uuid id PK
        uuid destinatario_id "→ idt_usuario"
        varchar tipo "AVALIACAO_APROVADA, AVALIACAO_REVISAO, ENTREGA_RECEBIDA, MATRICULA_REALIZADA, NIVEL_ALCANCADO ou BENEFICIO_CONCEDIDO"
        varchar titulo
        varchar texto
        varchar link
        uuid origem_id "depende do tipo"
        timestamptz lida_em "opcional"
        timestamptz criada_em
    }
```

O texto é gravado quando a notificação nasce, e não montado na leitura (ADR-010). A
unicidade de (`destinatario_id`, `tipo`, `origem_id`) impede que um evento repetido gere
o mesmo aviso duas vezes.

### 3.9 `biblioteca`

```mermaid
erDiagram
    bib_material {
        uuid id PK
        uuid arquivo_id UK "→ arq_arquivo"
        uuid professor_id "→ idt_usuario"
        uuid fase_id "opcional, → jrn_fase"
        varchar titulo
        varchar descricao
        varchar categoria "opcional"
        bool visivel
        bigint visualizacoes
        bigint downloads
        timestamptz publicado_em
    }
```

### 3.10 `comunidade`

```mermaid
erDiagram
    com_postagem ||--o{ com_comentario : "recebe"
    com_postagem {
        uuid id PK
        uuid autor_id "→ idt_usuario"
        uuid fase_id "→ jrn_fase"
        varchar titulo
        text conteudo
        bool fixada
        timestamptz fixada_em "preenchido só quando fixada"
        timestamptz publicada_em
    }
    com_comentario {
        uuid id PK
        uuid postagem_id FK
        uuid autor_id "→ idt_usuario"
        varchar conteudo
        timestamptz publicado_em
    }
```

---

## 4. Regras de domínio garantidas pelo banco

| Regra | Como o banco garante | Onde |
|---|---|---|
| Um aluno, uma jornada | `UNIQUE (aluno_id)` | `jrn_jornada` |
| Aluno em no máximo uma turma ativa | índice único parcial `WHERE estado = 'ATIVA'` | `trm_matricula` |
| Cada tentativa é uma versão numerada | `UNIQUE (jornada_id, etapa_id, numero_versao)` | `sub_submissao` |
| Uma avaliação por versão | `UNIQUE (submissao_id)` | `sub_feedback` |
| XP não é creditado duas vezes (RF73) | `UNIQUE (jornada_id, origem, origem_id)` | `gam_credito_xp` |
| Emblema conquistado uma vez | `UNIQUE (jornada_id, emblema_id)` | `gam_emblema_conquistado` |
| Benefício concedido uma vez por aluno | `UNIQUE (beneficio_id, aluno_id)` | `gam_beneficio_concedido` |
| Um trecho da frase por fase | `UNIQUE (fase_id)` | `gam_trecho_da_frase` |
| Aviso não duplica | `UNIQUE (destinatario_id, tipo, origem_id)` | `ntf_notificacao` |
| Estado da etapa só assume os 5 valores de `CLAUDE.md` §10 | `CHECK` na coluna `estado` | `jrn_progresso_etapa` |

E as que o banco **não** garante, porque dependem do código:

- **Submissão imutável e histórico permanente** (regras 1 e 2): não há `UPDATE` nem
  `DELETE` de submissão ou feedback no código.
- **Integridade entre módulos**: sem FK, quem confere que o id existe é a Facade do
  módulo dono.
- **Aprovação reversível** (regra 3): a transição `APROVADA → EM_ANALISE` fica no
  domínio do módulo `jornada`.

---

## 5. Como regenerar

Com o banco no ar (`docker compose up -d`) e o backend iniciado ao menos uma vez (é ele
que aplica as migrations), estas consultas trazem tudo o que está neste documento:

```bash
# Colunas
docker exec jornada-postgres psql -U jornada -d jornada_cientifica -Atc "
select table_name, column_name, data_type, is_nullable
from information_schema.columns
where table_schema = 'public' and table_name <> 'flyway_schema_history'
order by table_name, ordinal_position;"

# Chaves primárias, estrangeiras, únicas e CHECK
docker exec jornada-postgres psql -U jornada -d jornada_cientifica -Atc "
select conrelid::regclass::text, contype::text, pg_get_constraintdef(oid)
from pg_constraint
where connamespace = 'public'::regnamespace and contype in ('p', 'f', 'u', 'c')
order by 1;"

# Índices únicos parciais (não aparecem em pg_constraint)
docker exec jornada-postgres psql -U jornada -d jornada_cientifica -Atc "
select tablename, indexdef from pg_indexes
where schemaname = 'public' and indexdef like '%UNIQUE%' and indexdef like '%WHERE%';"
```

Para conferir a regra da seção 1, uma FK que cruza módulo aparece na segunda consulta
como `FOREIGN KEY (...) REFERENCES` com um prefixo de tabela diferente do da tabela de
origem.
