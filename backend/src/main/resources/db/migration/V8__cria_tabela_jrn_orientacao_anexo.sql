-- Uma orientacao passa a poder ter varios anexos.
--
-- Ate aqui a referencia era a coluna jrn_orientacao.anexo_arquivo_id, que so
-- comportava um arquivo: publicar de novo com outro anexo substituia o anterior.
-- A tabela abaixo troca essa coluna por uma relacao de um para muitos.
--
-- arquivo_id NAO tem foreign key de proposito: arq_arquivo pertence ao modulo
-- `arquivo`, e nao existe FK entre tabelas de modulos diferentes (secao 5 do
-- CLAUDE.md). Guardamos o UUID e resolvemos o metadado pela ArquivoFacade.

CREATE TABLE jrn_orientacao_anexo (
    id            UUID PRIMARY KEY,
    orientacao_id UUID NOT NULL REFERENCES jrn_orientacao (id),
    arquivo_id    UUID NOT NULL,
    ordem         INT NOT NULL,
    anexado_em    TIMESTAMPTZ NOT NULL,

    -- O mesmo arquivo nao entra duas vezes na mesma orientacao.
    CONSTRAINT uk_jrn_orientacao_anexo UNIQUE (orientacao_id, arquivo_id)
);

CREATE INDEX idx_jrn_orientacao_anexo_orientacao ON jrn_orientacao_anexo (orientacao_id);

-- Leva o anexo unico que ja existia para a tabela nova, para nenhuma orientacao
-- publicada perder o arquivo dela nesta migracao.
INSERT INTO jrn_orientacao_anexo (id, orientacao_id, arquivo_id, ordem, anexado_em)
SELECT gen_random_uuid(), id, anexo_arquivo_id, 1, atualizada_em
FROM jrn_orientacao
WHERE anexo_arquivo_id IS NOT NULL;

ALTER TABLE jrn_orientacao DROP COLUMN anexo_arquivo_id;
