-- Reuniao de orientacao de 21/09/2026: as Fases 3 e 4 foram renomeadas (V17, no modulo
-- jornada) e o emblema de cada fase acompanha o nome dela. JC0037 e JC0038.
--
-- Migration propria, e nao junto da V17: gam_emblema pertence ao modulo gamificacao
-- (ADR-005), que nao conhece as tabelas da jornada, e cada modulo mexe so nas suas.
--
-- O UPDATE vai pelo id, como na V16. Trocar o codigo e seguro: gam_emblema_conquistado
-- aponta para o emblema pelo id, que nao muda, e nenhum codigo le o valor de codigo
-- para decidir nada. Rodar de novo grava os mesmos valores.
UPDATE gam_emblema
SET codigo = 'ARQUITETO_DE_METODOLOGIA',
    nome   = 'Arquiteto de Metodologia'
WHERE id = '4b1a0002-0000-4000-8000-000000000003';

UPDATE gam_emblema
SET codigo = 'MESTRE_DE_RESULTADOS',
    nome   = 'Mestre de Resultados'
WHERE id = '4b1a0002-0000-4000-8000-000000000004';
