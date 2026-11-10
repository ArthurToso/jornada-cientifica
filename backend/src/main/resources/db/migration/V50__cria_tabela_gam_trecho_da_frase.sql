-- Frase da jornada (JC0129, RF89, ADR-016): o trecho que o professor cadastra em cada
-- fase. Juntos, na ordem das fases, os trechos formam a frase que o aluno ve completa
-- ao terminar a jornada.
--
-- Um trecho por fase, igual para todos os alunos: fase_id e UNIQUE. Fase sem linha aqui
-- e fase sem trecho.
--
-- fase_id e um UUID opaco, sem foreign key: a fase e do modulo jornada (CLAUDE.md
-- secao 5). Quem confere que a fase existe e a JornadaFacade, no cadastro.
--
-- Nao ha tabela de "trecho ganho pelo aluno": o aluno ganhou o trecho quando ja concluiu
-- a fase alguma vez, e isso o livro-razao de XP ja guarda (gam_credito_xp com origem
-- FASE). Por isso o aluno sempre ve o texto atual, mesmo que o professor o troque depois
-- (decisao de 10/11/2026).
CREATE TABLE gam_trecho_da_frase (
    id            UUID PRIMARY KEY,
    fase_id       UUID NOT NULL,
    texto         VARCHAR(40) NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_gam_trecho_da_frase_fase UNIQUE (fase_id)
);
