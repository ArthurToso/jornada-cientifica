-- O nome oficial da Fase 4 e "Arquiteto de Testes", conforme o material do professor,
-- e o emblema da fase acompanha. A V11 ja foi aplicada, entao a correcao entra como
-- migration nova em vez de editar a V11.
--
-- Trocar o codigo e seguro: gam_emblema_conquistado aponta para o emblema pelo id,
-- que nao muda, e nenhum codigo le o valor de codigo para decidir nada.
UPDATE gam_emblema
SET codigo = 'ARQUITETO_DE_TESTES',
    nome   = 'Arquiteto de Testes'
WHERE id = '4b1a0002-0000-4000-8000-000000000004';
