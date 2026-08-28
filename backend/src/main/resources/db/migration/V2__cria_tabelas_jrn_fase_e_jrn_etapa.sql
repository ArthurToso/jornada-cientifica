CREATE TABLE jrn_fase (
    id                     UUID PRIMARY KEY,
    ordem                  INT NOT NULL,
    nome                   VARCHAR(150) NOT NULL,
    descricao              TEXT NOT NULL,
    tempo_estimado_minutos INT NOT NULL,
    xp_conclusao           INT NOT NULL,
    criado_em              TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_jrn_fase_ordem UNIQUE (ordem)
);

CREATE TABLE jrn_etapa (
    id             UUID PRIMARY KEY,
    fase_id        UUID NOT NULL REFERENCES jrn_fase (id),
    ordem          INT NOT NULL,
    nome           VARCHAR(150) NOT NULL,
    enunciado      TEXT NOT NULL,
    dicas          TEXT,
    tipo_producao  VARCHAR(20) NOT NULL,
    tamanho_minimo INT,
    tamanho_maximo INT,
    xp_conclusao   INT NOT NULL,
    criado_em      TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_jrn_etapa_fase_ordem UNIQUE (fase_id, ordem),
    CONSTRAINT ck_jrn_etapa_tipo_producao CHECK (tipo_producao IN ('TEXTO_CURTO', 'TEXTO_RICO', 'ARQUIVOS')),
    CONSTRAINT ck_jrn_etapa_tamanhos CHECK (
        tamanho_minimo IS NULL OR tamanho_maximo IS NULL OR tamanho_maximo >= tamanho_minimo
    )
);
