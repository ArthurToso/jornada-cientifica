-- O nome oficial da Fase 4 e "Arquiteto de Testes", conforme o material do professor.
--
-- O catalogo de fases e semeado pelo SeedCatalogoLocal, que so cria a fase quando
-- ainda nao existe nenhuma com a mesma ordem e nunca atualiza linha existente. Por
-- isso corrigir so o seed nao basta: um banco semeado enquanto o seed usava o nome
-- errado ("Arquiteto de Teses") continuaria errado. Este UPDATE alinha esses bancos.
-- Em banco sem essa linha ele nao altera nada.
UPDATE jrn_fase
SET nome = 'Arquiteto de Testes'
WHERE ordem = 4
  AND nome = 'Arquiteto de Teses';
