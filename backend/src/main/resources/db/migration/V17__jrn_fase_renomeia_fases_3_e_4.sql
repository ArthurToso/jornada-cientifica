-- Reuniao de orientacao de 21/09/2026: a Fase 3 passa a se chamar "Arquiteto de
-- Metodologia" (antes "Mestre em Metodologia") e a Fase 4, "Mestre de Resultados"
-- (antes "Arquiteto de Testes"), com a entrega trocada para a secao de Resultados.
-- JC0037 e JC0038.
--
-- Mesmo motivo da V15: o SeedCatalogoLocal so cria a fase quando nao existe nenhuma com
-- a mesma ordem e nunca atualiza linha existente. Corrigir so o seed deixaria errado todo
-- banco ja semeado. Estes UPDATEs alinham esses bancos.
--
-- O "AND nome = <antigo>" e a trava: banco novo (ja semeado com o nome certo) ou fase
-- renomeada a mao por outra pessoa nao sao tocados. Rodar de novo altera zero linhas.
UPDATE jrn_fase
SET nome = 'Arquiteto de Metodologia'
WHERE ordem = 3
  AND nome = 'Mestre em Metodologia';

UPDATE jrn_fase
SET nome      = 'Mestre de Resultados',
    descricao = 'Escrita da seção de Resultados do artigo.'
WHERE ordem = 4
  AND nome = 'Arquiteto de Testes';
