CREATE TABLE jrn_jornada (
    id          UUID PRIMARY KEY,
    aluno_id    UUID NOT NULL,
    xp_total    INT NOT NULL DEFAULT 0,
    iniciada_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_jrn_jornada_aluno UNIQUE (aluno_id)
);

CREATE TABLE jrn_progresso_etapa (
    id              UUID PRIMARY KEY,
    jornada_id      UUID NOT NULL REFERENCES jrn_jornada (id),
    etapa_id        UUID NOT NULL REFERENCES jrn_etapa (id),
    estado          VARCHAR(25) NOT NULL,
    xp_concedido    BOOLEAN NOT NULL DEFAULT FALSE,
    versao_otimista BIGINT NOT NULL DEFAULT 0,
    iniciada_em     TIMESTAMPTZ,
    atualizada_em   TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_jrn_progresso_etapa_jornada_etapa UNIQUE (jornada_id, etapa_id),
    CONSTRAINT ck_jrn_progresso_etapa_estado CHECK (
        estado IN ('NAO_INICIADA', 'EM_ANDAMENTO', 'EM_ANALISE', 'APROVADA', 'REVISAO_NECESSARIA')
    )
);
