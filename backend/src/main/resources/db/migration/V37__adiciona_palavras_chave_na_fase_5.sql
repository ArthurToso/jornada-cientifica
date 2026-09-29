INSERT INTO jrn_etapa (
    id, fase_id, ordem, nome, enunciado, dicas, tipo_producao,
    tamanho_minimo, tamanho_maximo, xp_conclusao, obrigatoria, criado_em
)
SELECT gen_random_uuid(), id, 3,
       'Palavras-chave',
       'Informe de três a seis palavras-chave que representam o tema do artigo.',
       'Separe os termos por vírgula e prefira expressões específicas do seu problema.',
       'TEXTO_CURTO', 10, 300, 20, TRUE, NOW()
FROM jrn_fase
WHERE ordem = 5
  AND NOT EXISTS (
      SELECT 1 FROM jrn_etapa etapa
      WHERE etapa.fase_id = jrn_fase.id AND etapa.nome = 'Palavras-chave'
  );
