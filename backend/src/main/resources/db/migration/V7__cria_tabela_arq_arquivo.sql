CREATE TABLE arq_arquivo (
    id                    UUID PRIMARY KEY,
    nome_original         VARCHAR(255) NOT NULL,
    caminho_armazenamento VARCHAR(500) NOT NULL,
    tipo_conteudo         VARCHAR(150) NOT NULL,
    tamanho_bytes         BIGINT NOT NULL,
    enviado_por           UUID NOT NULL,
    enviado_em            TIMESTAMPTZ NOT NULL
);
