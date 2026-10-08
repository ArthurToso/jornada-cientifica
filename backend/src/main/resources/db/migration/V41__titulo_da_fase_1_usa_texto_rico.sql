-- O titulo do artigo (Fase 1) passa a ser escrito no editor rico, como as demais
-- etapas de escrita: o aluno pode usar italico (nome cientifico), negrito e
-- sub/sobrescrito (formulas como CO2). A barra do titulo e reduzida no frontend.
--
-- Mesmo motivo da V19: o SeedCatalogoLocal so cria a etapa quando ela nao existe e
-- nunca atualiza linha existente, entao o banco ja semeado continuaria em TEXTO_CURTO.
--
-- As submissoes ja enviadas NAO mudam: o formato e gravado em cada submissao
-- (sub_submissao.formato, V9), entao os titulos antigos seguem TEXTO_CURTO e quem le
-- (preview, exportacao LaTeX) decide pelo formato da submissao, nao pelo da etapa.
-- Rodar de novo altera zero linhas.
UPDATE jrn_etapa
SET tipo_producao = 'TEXTO_RICO'
WHERE nome = 'Título do Artigo'
  AND tipo_producao = 'TEXTO_CURTO'
  AND fase_id IN (SELECT id FROM jrn_fase WHERE ordem = 1);
