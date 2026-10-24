-- Edicao final do artigo por secao (JC0066, RF86, ADR-014).
--
-- 1. Novo tipo de producao ARTIGO_FINAL, na etapa e na submissao. O CHECK nao aceita
--    ALTER: e preciso derrubar e recriar com a lista nova.
ALTER TABLE jrn_etapa DROP CONSTRAINT ck_jrn_etapa_tipo_producao;
ALTER TABLE jrn_etapa ADD CONSTRAINT ck_jrn_etapa_tipo_producao
    CHECK (tipo_producao IN ('TEXTO_CURTO', 'TEXTO_RICO', 'ARQUIVOS', 'ARTIGO_FINAL'));

ALTER TABLE sub_submissao DROP CONSTRAINT ck_sub_submissao_formato;
ALTER TABLE sub_submissao ADD CONSTRAINT ck_sub_submissao_formato
    CHECK (formato IN ('TEXTO_CURTO', 'TEXTO_RICO', 'ARQUIVOS', 'ARTIGO_FINAL'));

-- 2. A etapa criada pela V38 passa a ser ARTIGO_FINAL. Os limites de tamanho saem da
--    etapa porque passam a valer por secao, com os limites da etapa de origem.
--
--    Mesmo motivo da V41: o SeedCatalogoLocal so cria etapa que nao existe e nunca
--    atualiza linha existente, entao o banco ja semeado precisa desta correcao.
--
--    As submissoes ja enviadas nesta etapa como TEXTO_RICO NAO mudam (regra 1): o
--    formato fica gravado em cada submissao, e quem le decide por ele.
--    Rodar de novo altera zero linhas.
UPDATE jrn_etapa
SET tipo_producao = 'ARTIGO_FINAL',
    tamanho_minimo = NULL,
    tamanho_maximo = NULL
WHERE nome = 'Edição final do artigo'
  AND tipo_producao = 'TEXTO_RICO'
  AND fase_id IN (SELECT id FROM jrn_fase WHERE ordem = 5);
