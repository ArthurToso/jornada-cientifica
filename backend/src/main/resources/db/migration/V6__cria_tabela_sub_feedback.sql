CREATE TABLE sub_feedback (
    id           UUID PRIMARY KEY,
    submissao_id UUID NOT NULL REFERENCES sub_submissao (id),
    professor_id UUID NOT NULL,
    decisao      VARCHAR(20) NOT NULL,
    comentario   TEXT NOT NULL,
    avaliado_em  TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_sub_feedback_submissao UNIQUE (submissao_id),
    CONSTRAINT ck_sub_feedback_decisao CHECK (decisao IN ('APROVADO', 'REVISAO_NECESSARIA'))
);
