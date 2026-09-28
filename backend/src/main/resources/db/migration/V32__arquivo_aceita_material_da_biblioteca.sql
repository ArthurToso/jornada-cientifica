ALTER TABLE arq_arquivo DROP CONSTRAINT ck_arq_arquivo_origem;

ALTER TABLE arq_arquivo ADD CONSTRAINT ck_arq_arquivo_origem
    CHECK (origem IN ('ANEXO_ORIENTACAO', 'PRODUCAO_ALUNO', 'ANEXO_BENEFICIO', 'MATERIAL_BIBLIOTECA'));
