CREATE TABLE bib_material (
    id            UUID PRIMARY KEY,
    arquivo_id    UUID NOT NULL,
    professor_id  UUID NOT NULL,
    fase_id       UUID,
    titulo        VARCHAR(150) NOT NULL,
    descricao     VARCHAR(2000) NOT NULL,
    categoria     VARCHAR(100),
    visivel       BOOLEAN NOT NULL,
    publicado_em  TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_bib_material_arquivo UNIQUE (arquivo_id)
);

CREATE INDEX idx_bib_material_fase ON bib_material (fase_id);
CREATE INDEX idx_bib_material_categoria ON bib_material (categoria);
