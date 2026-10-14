-- Comentarios nas postagens do forum (JC0059, RF45, RF64, RF65).
--
-- postagem_id TEM foreign key: com_comentario e com_postagem sao do mesmo modulo
-- (comunidade), e o ADR-007 so proibe FK entre modulos diferentes. Sem ON DELETE: o que
-- acontece com os comentarios quando a postagem for apagada e decisao da JC0060.
--
-- autor_id guarda so o UUID, sem FK para idt_usuario (outro modulo).
--
-- conteudo e texto simples (RF45), ate 500 caracteres (RF64), contados depois de tirar
-- os espacos das pontas, a mesma conta do contador da tela.
CREATE TABLE com_comentario (
    id            UUID PRIMARY KEY,
    postagem_id   UUID NOT NULL REFERENCES com_postagem (id),
    autor_id      UUID NOT NULL,
    conteudo      VARCHAR(500) NOT NULL,
    publicado_em  TIMESTAMPTZ NOT NULL
);

-- Os comentarios sao sempre lidos por postagem, do mais antigo para o mais recente.
CREATE INDEX idx_com_comentario_postagem ON com_comentario (postagem_id, publicado_em);
