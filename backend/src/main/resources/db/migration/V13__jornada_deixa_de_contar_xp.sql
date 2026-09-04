-- O XP passa a ser do modulo gamificacao (ADR-005). Antes de derrubar a coluna,
-- reconstroi o livro-razao a partir do que jornada ja tinha registrado: cada etapa
-- com xp_concedido = TRUE virou, no passado, um credito de XP de origem ETAPA.
--
-- Nao ha credito de origem FASE para reconstruir: a conclusao de fase nao era
-- rastreada antes desta fatia.
INSERT INTO gam_credito_xp (id, jornada_id, origem, origem_id, xp, concedido_em)
SELECT gen_random_uuid(), pe.jornada_id, 'ETAPA', pe.etapa_id, e.xp_conclusao, pe.atualizada_em
FROM jrn_progresso_etapa pe
JOIN jrn_etapa e ON e.id = pe.etapa_id
WHERE pe.xp_concedido = TRUE;

-- A soma sai numa subconsulta propria e so depois vira nivel: um agregado dentro de
-- uma subconsulta correlacionada, na mesma lista do GROUP BY, e territorio cinzento.
INSERT INTO gam_pontuacao (id, jornada_id, xp_total, nivel_numero, versao_otimista, atualizada_em)
SELECT
    gen_random_uuid(),
    totais.jornada_id,
    totais.xp_total,
    COALESCE((SELECT MAX(n.numero) FROM gam_nivel n WHERE n.xp_minimo <= totais.xp_total), 1),
    0,
    NOW()
FROM (
    SELECT c.jornada_id AS jornada_id, SUM(c.xp) AS xp_total
    FROM gam_credito_xp c
    GROUP BY c.jornada_id
) AS totais;

ALTER TABLE jrn_jornada DROP COLUMN xp_total;
