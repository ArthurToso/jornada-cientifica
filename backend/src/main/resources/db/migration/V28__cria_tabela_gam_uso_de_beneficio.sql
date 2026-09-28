-- Historico do uso dos beneficios concedidos (JC0082, RF78).
--
-- utilizado_em e marcado_por em gam_beneficio_concedido dizem o ESTADO ATUAL, que e o
-- que a tela de Conquistas le. Esta tabela guarda cada ACAO, e nunca e apagada: a
-- issue pede que o desfazer tambem fique registrado. Marcar e desfazer tres vezes
-- deixa seis linhas aqui, e o estado atual continua numa leitura so.
--
-- concessao_id tem FK: gam_beneficio_concedido e do mesmo modulo. professor_id e UUID
-- de identidade, sem FK (CLAUDE.md secao 5).
CREATE TABLE gam_uso_de_beneficio (
    id            UUID PRIMARY KEY,
    concessao_id  UUID NOT NULL REFERENCES gam_beneficio_concedido (id),
    acao          VARCHAR(20) NOT NULL,
    professor_id  UUID NOT NULL,
    registrado_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT ck_gam_uso_de_beneficio_acao CHECK (acao IN ('MARCADO', 'DESFEITO'))
);

CREATE INDEX ix_gam_uso_de_beneficio_concessao ON gam_uso_de_beneficio (concessao_id);
