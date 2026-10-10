-- Postagens do forum da Comunidade (JC0058, RF42-RF44).
--
-- autor_id e fase_id guardam so o UUID, sem FOREIGN KEY: idt_usuario e jrn_fase sao de
-- outros modulos (ADR-007). O nome do autor e o da fase sao resolvidos pelas Facades na
-- leitura.
--
-- conteudo e o Delta do Quill em JSON (ADR-004), por isso TEXT e nao VARCHAR: o limite
-- da postagem (RF63, JC0061) e de palavras do texto, nao de caracteres do JSON.
CREATE TABLE com_postagem (
    id            UUID PRIMARY KEY,
    autor_id      UUID NOT NULL,
    fase_id       UUID NOT NULL,
    titulo        VARCHAR(200) NOT NULL,
    conteudo      TEXT NOT NULL,
    publicada_em  TIMESTAMPTZ NOT NULL
);

-- A listagem e sempre "mais recente primeiro" (RF43).
CREATE INDEX idx_com_postagem_publicada_em ON com_postagem (publicada_em DESC);
