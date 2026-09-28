-- Beneficios concedidos aos alunos (JC0081, RF77, ADR-009).
--
-- beneficio_id tem foreign key de verdade: gam_beneficio e do mesmo modulo. aluno_id e
-- marcado_por sao UUIDs de identidade, sem FK (CLAUDE.md secao 5).
--
-- A UNIQUE (beneficio_id, aluno_id) e a defesa contra evento repetido em forma de
-- schema, como a do livro-razao de XP (ADR-005 secao 3): o FaseConcluidaEvent pode
-- chegar mais de uma vez, e o aluno recebe cada beneficio no maximo uma vez.
--
-- utilizado_em e marcado_por ficam nulos ate a JC0082, quando o professor marca que o
-- beneficio ja foi usado.
CREATE TABLE gam_beneficio_concedido (
    id           UUID PRIMARY KEY,
    beneficio_id UUID NOT NULL REFERENCES gam_beneficio (id),
    aluno_id     UUID NOT NULL,
    concedido_em TIMESTAMPTZ NOT NULL,
    utilizado_em TIMESTAMPTZ,
    marcado_por  UUID,

    CONSTRAINT uk_gam_beneficio_concedido UNIQUE (beneficio_id, aluno_id)
);

-- A tela de Conquistas lista os beneficios do aluno.
CREATE INDEX ix_gam_beneficio_concedido_aluno ON gam_beneficio_concedido (aluno_id);
