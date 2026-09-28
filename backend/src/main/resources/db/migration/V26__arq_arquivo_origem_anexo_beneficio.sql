-- Origem nova para o anexo de beneficio (JC0080, ADR-009 secao 4). Mesmas regras do
-- anexo de orientacao: qualquer autenticado com o id baixa, e o professor pode excluir.
-- Separada da V25 porque cada migration mexe nas tabelas de um modulo so.
ALTER TABLE arq_arquivo DROP CONSTRAINT ck_arq_arquivo_origem;

ALTER TABLE arq_arquivo ADD CONSTRAINT ck_arq_arquivo_origem
    CHECK (origem IN ('ANEXO_ORIENTACAO', 'PRODUCAO_ALUNO', 'ANEXO_BENEFICIO'));
