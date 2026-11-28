-- Sem o jogo (ADR-017), a Fase 5 deixa de se chamar "Boss Fight: O Criador de Artigos" e
-- passa a ser so "O Criador de Artigos", como nos prototipos do professor. JC0133.
--
-- Mesmo motivo da V17 e da V19: o SeedCatalogoLocal so cria a fase quando ela nao existe
-- e nunca atualiza linha existente, entao o banco ja semeado continuaria com o nome
-- antigo. O "AND nome = <antigo>" e a trava: banco novo (ja semeado com o nome certo) ou
-- fase renomeada a mao nao sao tocados. Rodar de novo altera zero linhas.
UPDATE jrn_fase
SET nome = 'O Criador de Artigos'
WHERE ordem = 5
  AND nome = 'Boss Fight: O Criador de Artigos';
