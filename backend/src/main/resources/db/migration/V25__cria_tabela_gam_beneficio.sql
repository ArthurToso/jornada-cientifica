-- Beneficios que o professor oferece a quem concluir uma fase (JC0080, RF76, ADR-009).
--
-- professor_id, fase_id e anexo_id sao UUIDs opacos, sem foreign key: professor e de
-- identidade, fase e de jornada, anexo e de arquivo (CLAUDE.md secao 5). Quem confere
-- que a fase existe e a JornadaFacade, no cadastro.
--
-- fase_id, e nao a ordem da fase como no gam_emblema: o emblema e catalogo semeado
-- junto com as fases, e o beneficio e cadastrado por uma pessoa escolhendo uma fase
-- da lista. O id nao muda se a ordem das fases for reconfigurada (RNF14).
--
-- ativo: desativar para as concessoes novas (JC0081) sem apagar o que ja foi dado.
CREATE TABLE gam_beneficio (
    id            UUID PRIMARY KEY,
    professor_id  UUID NOT NULL,
    fase_id       UUID NOT NULL,
    titulo        VARCHAR(150) NOT NULL,
    descricao     TEXT NOT NULL,
    anexo_id      UUID,
    ativo         BOOLEAN NOT NULL,
    criado_em     TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ NOT NULL
);

-- A tela do professor lista os beneficios dele; a concessao (JC0081) procura os do
-- professor para uma fase.
CREATE INDEX ix_gam_beneficio_professor_fase ON gam_beneficio (professor_id, fase_id);
