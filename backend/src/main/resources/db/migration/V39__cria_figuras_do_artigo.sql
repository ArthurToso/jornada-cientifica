CREATE TABLE art_figura (
    id UUID PRIMARY KEY,
    aluno_id UUID NOT NULL,
    etapa_id UUID NOT NULL,
    arquivo_id UUID NOT NULL,
    legenda VARCHAR(500) NOT NULL,
    fonte VARCHAR(300),
    ordem INTEGER NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_art_figura_etapa ON art_figura (aluno_id, etapa_id, ordem);
