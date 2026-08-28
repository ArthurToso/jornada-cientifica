CREATE TABLE sub_submissao (
    id                 UUID PRIMARY KEY,
    jornada_id         UUID NOT NULL,
    etapa_id           UUID NOT NULL,
    numero_versao      INT NOT NULL,
    conteudo           TEXT NOT NULL,
    tamanho_caracteres INT NOT NULL,
    enviada_em         TIMESTAMPTZ NOT NULL,
    enviada_por        UUID NOT NULL,

    CONSTRAINT uk_sub_submissao_versao UNIQUE (jornada_id, etapa_id, numero_versao)
);
