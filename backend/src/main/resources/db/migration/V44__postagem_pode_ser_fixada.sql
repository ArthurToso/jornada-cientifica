-- Postagens fixadas pelo professor no topo do forum (JC0061, RF61).
--
-- fixada_em guarda QUANDO foi fixada: entre as fixadas, a fixada por ultimo vem
-- primeiro (decisao de 14/10/2026). Uma postagem nao fixada tem fixada_em nulo.
--
-- O CHECK amarra as duas colunas: fixada = true sempre com data, fixada = false sempre
-- sem. Sem ele, um UPDATE feito a mao poderia deixar uma postagem "fixada" sem data, e
-- ela cairia num lugar imprevisivel da lista.
--
-- DEFAULT false preenche as postagens que ja existem: ninguem nasce fixado.
ALTER TABLE com_postagem
    ADD COLUMN fixada BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN fixada_em TIMESTAMPTZ,
    ADD CONSTRAINT ck_com_postagem_fixada_tem_data CHECK (fixada = (fixada_em IS NOT NULL));
