-- Foto de perfil do usuario (JC0064, RF58, ADR-013).
--
-- foto_arquivo_id guarda so o UUID do arquivo, sem FOREIGN KEY: arq_arquivo e do
-- modulo arquivo, e o ADR-007 proibe FK entre modulos. A identidade resolve o arquivo
-- pela ArquivoFacade. Nulo = sem foto; a tela mostra as iniciais.
ALTER TABLE idt_usuario ADD COLUMN foto_arquivo_id UUID;

-- A origem nova precisa entrar no CHECK, do mesmo jeito que a V26 e a V32 fizeram.
ALTER TABLE arq_arquivo DROP CONSTRAINT ck_arq_arquivo_origem;

ALTER TABLE arq_arquivo ADD CONSTRAINT ck_arq_arquivo_origem
    CHECK (origem IN ('ANEXO_ORIENTACAO', 'PRODUCAO_ALUNO', 'ANEXO_BENEFICIO', 'MATERIAL_BIBLIOTECA',
                      'FOTO_PERFIL'));
