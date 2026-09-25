-- Reuniao de orientacao de 21/09/2026: a Fase 5 passa a ter Resumo, Conclusao e a edicao
-- final do artigo completo (JC0039, JC0066). A descricao da fase acompanha. JC0039.
--
-- Mesmo motivo da V15 e da V17: o SeedCatalogoLocal so cria a fase quando ela nao existe
-- e nunca atualiza linha existente, entao o banco ja semeado continuaria com o texto
-- antigo. O "AND descricao = <antiga>" e a trava: banco novo (ja com o texto certo) ou
-- descricao editada a mao nao sao tocados. Rodar de novo altera zero linhas.
UPDATE jrn_fase
SET descricao = 'Escrita do Resumo e da Conclusão, e edição final do artigo completo, exportado em LaTeX.'
WHERE ordem = 5
  AND descricao = 'Escrita do artigo final e exportação em LaTeX.';
