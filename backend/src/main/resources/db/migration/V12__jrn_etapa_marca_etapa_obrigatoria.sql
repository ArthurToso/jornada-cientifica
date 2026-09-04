-- RF34 fala em "todas as etapas obrigatorias de uma fase". Ate aqui nao havia como
-- marcar uma etapa como opcional — toda etapa cadastrada contava. O DEFAULT TRUE
-- mantem esse comportamento para as etapas que ja existem.
ALTER TABLE jrn_etapa ADD COLUMN obrigatoria BOOLEAN NOT NULL DEFAULT TRUE;
