CREATE TABLE art_referencia (
    id UUID PRIMARY KEY,
    aluno_id UUID NOT NULL,
    titulo VARCHAR(300) NOT NULL,
    autores VARCHAR(500) NOT NULL,
    ano INTEGER,
    veiculo VARCHAR(300),
    doi VARCHAR(200),
    arquivo_id UUID,
    criado_em TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_art_referencia_aluno ON art_referencia (aluno_id, criado_em);
