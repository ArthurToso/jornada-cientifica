CREATE TABLE jrn_orientacao (
    id               UUID PRIMARY KEY,
    fase_id          UUID NOT NULL REFERENCES jrn_fase (id),
    texto            TEXT NOT NULL,
    anexo_arquivo_id UUID,
    publicada_em     TIMESTAMPTZ NOT NULL,
    atualizada_em    TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_jrn_orientacao_fase UNIQUE (fase_id)
);
