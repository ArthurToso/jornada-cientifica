INSERT INTO jrn_etapa (
    id, fase_id, ordem, nome, enunciado, dicas, tipo_producao,
    tamanho_minimo, tamanho_maximo, xp_conclusao, obrigatoria, criado_em
)
SELECT gen_random_uuid(), id, 4,
       'Edição final do artigo',
       'Revise o artigo completo, incorporando as seções aprovadas e os ajustes orientados pelo professor.',
       'Confira título, resumo, palavras-chave, seções, figuras, referências e formatação antes de enviar.',
       'TEXTO_RICO', 3000, 50000, 80, TRUE, NOW()
FROM jrn_fase
WHERE ordem = 5
  AND NOT EXISTS (
      SELECT 1 FROM jrn_etapa etapa
      WHERE etapa.fase_id = jrn_fase.id AND etapa.nome = 'Edição final do artigo'
  );
