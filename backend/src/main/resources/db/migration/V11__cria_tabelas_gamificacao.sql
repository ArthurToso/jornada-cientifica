-- Modulo gamificacao. Nenhuma foreign key aponta para tabela de outro modulo:
-- jornada_id e um UUID opaco, resolvido pelo proprio evento que chegou.

-- Niveis: limiar configuravel em banco (RF08). O nivel do aluno e o maior nivel
-- cujo xp_minimo cabe no xp_total dele.
CREATE TABLE gam_nivel (
    id        UUID PRIMARY KEY,
    numero    INT NOT NULL,
    nome      VARCHAR(100) NOT NULL,
    xp_minimo INT NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_nivel_numero UNIQUE (numero),
    CONSTRAINT uk_gam_nivel_xp_minimo UNIQUE (xp_minimo),
    CONSTRAINT ck_gam_nivel_xp_minimo CHECK (xp_minimo >= 0)
);

-- Catalogo de emblemas (RF34, RF35). criterio_fase_ordem diz qual fase, ao ser
-- concluida, desbloqueia o emblema. E a ordem da fase (1 a 5), e nao o id: o
-- catalogo de fases mora em jornada e este modulo nao guarda chave de la.
CREATE TABLE gam_emblema (
    id                  UUID PRIMARY KEY,
    codigo              VARCHAR(60) NOT NULL,
    nome                VARCHAR(150) NOT NULL,
    descricao           TEXT NOT NULL,
    icone               VARCHAR(16) NOT NULL,
    criterio_fase_ordem INT NOT NULL,
    ordem_exibicao      INT NOT NULL,
    criado_em           TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_emblema_codigo UNIQUE (codigo),
    CONSTRAINT uk_gam_emblema_criterio UNIQUE (criterio_fase_ordem)
);

-- Livro-razao do XP: uma linha por credito concedido.
--
-- A UNIQUE (jornada_id, origem, origem_id) e a REGRA CRITICA em forma de schema:
-- reaprovar uma etapa ja aprovada nao pode conceder XP de novo. A checagem no
-- servico evita a excecao no caminho normal; esta restricao garante que nem uma
-- corrida entre duas transacoes consiga creditar duas vezes.
CREATE TABLE gam_credito_xp (
    id           UUID PRIMARY KEY,
    jornada_id   UUID NOT NULL,
    origem       VARCHAR(10) NOT NULL,
    origem_id    UUID NOT NULL,
    xp           INT NOT NULL,
    concedido_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_credito_xp_origem UNIQUE (jornada_id, origem, origem_id),
    CONSTRAINT ck_gam_credito_xp_origem CHECK (origem IN ('ETAPA', 'FASE')),
    CONSTRAINT ck_gam_credito_xp_valor CHECK (xp >= 0)
);

-- Total acumulado de uma jornada. E derivavel somando gam_credito_xp, mas fica
-- materializado aqui porque toda tela do aluno le esse numero.
CREATE TABLE gam_pontuacao (
    id              UUID PRIMARY KEY,
    jornada_id      UUID NOT NULL,
    xp_total        INT NOT NULL DEFAULT 0,
    nivel_numero    INT NOT NULL DEFAULT 1,
    versao_otimista BIGINT NOT NULL DEFAULT 0,
    atualizada_em   TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_pontuacao_jornada UNIQUE (jornada_id),
    CONSTRAINT ck_gam_pontuacao_xp_total CHECK (xp_total >= 0)
);

CREATE TABLE gam_emblema_conquistado (
    id             UUID PRIMARY KEY,
    jornada_id     UUID NOT NULL,
    emblema_id     UUID NOT NULL REFERENCES gam_emblema (id),
    conquistado_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_emblema_conquistado UNIQUE (jornada_id, emblema_id)
);

-- Notificacao de subida de nivel (RF36). Uma linha por nivel alcancado; a UNIQUE
-- impede notificar duas vezes o mesmo nivel se o credito for reprocessado.
CREATE TABLE gam_notificacao_nivel (
    id           UUID PRIMARY KEY,
    jornada_id   UUID NOT NULL,
    nivel_numero INT NOT NULL,
    nivel_nome   VARCHAR(100) NOT NULL,
    lida         BOOLEAN NOT NULL DEFAULT FALSE,
    criada_em    TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_gam_notificacao_nivel UNIQUE (jornada_id, nivel_numero)
);

CREATE INDEX ix_gam_credito_xp_jornada ON gam_credito_xp (jornada_id);
CREATE INDEX ix_gam_emblema_conquistado_jornada ON gam_emblema_conquistado (jornada_id);
CREATE INDEX ix_gam_notificacao_nivel_jornada ON gam_notificacao_nivel (jornada_id);

-- Os limiares saem do catalogo de fases semeado hoje: fechar a Fase 1 rende 70 XP
-- (20 da etapa + 50 da fase) e fechar a Fase 2 rende mais 280.
INSERT INTO gam_nivel (id, numero, nome, xp_minimo, criado_em) VALUES
    ('4b1a0001-0000-4000-8000-000000000001', 1, 'Iniciante',    0,   NOW()),
    ('4b1a0001-0000-4000-8000-000000000002', 2, 'Aprendiz',     70,  NOW()),
    ('4b1a0001-0000-4000-8000-000000000003', 3, 'Pesquisador',  200, NOW()),
    ('4b1a0001-0000-4000-8000-000000000004', 4, 'Redator',      350, NOW()),
    ('4b1a0001-0000-4000-8000-000000000005', 5, 'Cientista',    600, NOW());

INSERT INTO gam_emblema (id, codigo, nome, descricao, icone, criterio_fase_ordem, ordem_exibicao, criado_em) VALUES
    ('4b1a0002-0000-4000-8000-000000000001', 'APRENDIZ_DE_TITULO', 'Aprendiz de Título',
     'Concedido ao concluir todas as etapas obrigatórias da Fase 1.', '🏅', 1, 1, NOW()),
    ('4b1a0002-0000-4000-8000-000000000002', 'ESPECIALISTA_EM_INTRODUCAO', 'Especialista em Introdução',
     'Concedido ao concluir todas as etapas obrigatórias da Fase 2.', '📚', 2, 2, NOW()),
    ('4b1a0002-0000-4000-8000-000000000003', 'MESTRE_EM_METODOLOGIA', 'Mestre em Metodologia',
     'Concedido ao concluir todas as etapas obrigatórias da Fase 3.', '🔬', 3, 3, NOW()),
    ('4b1a0002-0000-4000-8000-000000000004', 'ARQUITETO_DE_TESES', 'Arquiteto de Teses',
     'Concedido ao concluir todas as etapas obrigatórias da Fase 4.', '🏛️', 4, 4, NOW()),
    ('4b1a0002-0000-4000-8000-000000000005', 'CRIADOR_DE_ARTIGOS', 'Criador de Artigos',
     'Concedido ao concluir todas as etapas obrigatórias da Fase 5.', '👑', 5, 5, NOW());
