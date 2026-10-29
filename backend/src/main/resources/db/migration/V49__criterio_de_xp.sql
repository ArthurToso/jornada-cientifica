-- Criterio de calculo do XP (JC0090, ADR-015). Antes, cada valor foi escolhido caso a
-- caso; agora todos saem de tres regras:
--
-- 1. XP da etapa = 20 + esforco minimo exigido
--      texto:          +1 XP a cada 50 caracteres do tamanho_minimo
--      PDFs:           +10 XP por PDF minimo
--      edicao final:   +10 XP por secao do artigo revisada (8 secoes)
-- 2. Bonus da fase = 50 x numero da fase
-- 3. Limiar do nivel = XP acumulado ao concluir a fase que o nivel representa
--      Aprendiz = fim da Fase 1 (70), Pesquisador = fim da Fase 2 (330),
--      Redator = fim da Fase 4 (780), Cientista = fim da Fase 5 (1220).
--
-- O catalogo e semeado pelo SeedCatalogoLocal, que so insere e nunca atualiza linha
-- existente (mesmo motivo da V15). Estes UPDATEs alinham bancos ja semeados. Cada um
-- so troca o valor antigo conhecido: se o professor ja tiver mudado o XP de uma etapa,
-- a escolha dele fica. Em banco sem essas linhas nada muda.
--
-- XP ja concedido (gam_credito_xp) nao e recalculado: os valores novos valem so para
-- creditos futuros (regra 3 do CLAUDE.md). O nivel e derivado do XP na leitura, entao
-- quem tinha XP perto de um limiar antigo pode ver o nivel baixar.

-- Etapas
UPDATE jrn_etapa SET xp_conclusao = 50
WHERE xp_conclusao = 40 AND ordem = 1
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 2);         -- Artigos de Referencia (3 PDFs)

UPDATE jrn_etapa SET xp_conclusao = 50
WHERE xp_conclusao = 60 AND ordem = 2
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 2);         -- Introducao (1500 car.)

UPDATE jrn_etapa SET xp_conclusao = 50
WHERE xp_conclusao = 60 AND ordem = 1
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 3);         -- Metodologia (1500 car.)

UPDATE jrn_etapa SET xp_conclusao = 50
WHERE xp_conclusao = 60 AND ordem = 1
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 4);         -- Resultados (1500 car.)

UPDATE jrn_etapa SET xp_conclusao = 30
WHERE xp_conclusao = 60 AND ordem = 1
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 5);         -- Resumo (500 car.)

UPDATE jrn_etapa SET xp_conclusao = 40
WHERE xp_conclusao = 60 AND ordem = 2
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 5);         -- Conclusao (1000 car.)

UPDATE jrn_etapa SET xp_conclusao = 100
WHERE xp_conclusao = 80 AND ordem = 4
  AND fase_id = (SELECT id FROM jrn_fase WHERE ordem = 5);         -- Edicao final (8 secoes)

-- Titulo (20), Fundamentacao Teorica (60) e Palavras-chave (20) ja seguem o criterio.

-- Fases
UPDATE jrn_fase SET xp_conclusao = 100 WHERE ordem = 2 AND xp_conclusao = 120;
UPDATE jrn_fase SET xp_conclusao = 150 WHERE ordem = 3 AND xp_conclusao = 100;
UPDATE jrn_fase SET xp_conclusao = 200 WHERE ordem = 4 AND xp_conclusao = 150;
UPDATE jrn_fase SET xp_conclusao = 250 WHERE ordem = 5 AND xp_conclusao = 200;
-- A Fase 1 (50) ja segue o criterio.

-- Niveis. Do maior para o menor, para nao esbarrar na UNIQUE de xp_minimo no meio do
-- caminho. Iniciante (0) e Aprendiz (70) nao mudam.
UPDATE gam_nivel SET xp_minimo = 1220 WHERE numero = 5 AND xp_minimo = 600;
UPDATE gam_nivel SET xp_minimo = 780  WHERE numero = 4 AND xp_minimo = 350;
UPDATE gam_nivel SET xp_minimo = 330  WHERE numero = 3 AND xp_minimo = 200;
