-- Modulo turma. Nenhuma foreign key aponta para tabela de outro modulo:
-- professor_id e aluno_id sao UUIDs opacos de idt_usuario, resolvidos pela
-- IdentidadeFacade quando o nome ou o papel do usuario e necessario.

-- Turma de um professor. Um professor pode ter varias; codigo e o identificador
-- que ele digita e mostra para a turma, por isso e unico no sistema inteiro.
CREATE TABLE trm_turma (
    id           UUID PRIMARY KEY,
    nome         VARCHAR(150) NOT NULL,
    codigo       VARCHAR(30)  NOT NULL,
    periodo      VARCHAR(20)  NOT NULL,
    professor_id UUID         NOT NULL,
    criada_em    TIMESTAMPTZ  NOT NULL,

    CONSTRAINT uk_trm_turma_codigo UNIQUE (codigo)
);

CREATE INDEX ix_trm_turma_professor ON trm_turma (professor_id);

-- Vinculo aluno-turma. Desmatricular NAO apaga a linha: muda o estado para
-- INATIVA, para o historico de quem esteve em qual turma continuar legivel
-- depois (mesmo espirito da regra 2 do CLAUDE.md).
--
-- A foreign key para trm_turma e permitida: as duas tabelas sao do MESMO modulo.
CREATE TABLE trm_matricula (
    id             UUID PRIMARY KEY,
    turma_id       UUID        NOT NULL REFERENCES trm_turma (id),
    aluno_id       UUID        NOT NULL,
    estado         VARCHAR(10) NOT NULL,
    matriculado_em TIMESTAMPTZ NOT NULL,
    atualizada_em  TIMESTAMPTZ NOT NULL,

    CONSTRAINT ck_trm_matricula_estado CHECK (estado IN ('ATIVA', 'INATIVA'))
);

-- REGRA CRITICA em forma de schema: um aluno tem no maximo UMA matricula ativa.
--
-- E um indice unico PARCIAL (a clausula WHERE), recurso do Postgres que o
-- Hibernate nao geraria sozinho — por isso nasce escrito aqui. A unicidade vale
-- so entre as linhas ATIVA; o mesmo aluno pode ter quantas linhas INATIVA o
-- historico exigir, inclusive na mesma turma.
--
-- Com ele, "um aluno, uma jornada" (jrn_jornada.aluno_id e UNIQUE) passa a ter um
-- dono unico: nao existe a situacao de dois professores de turmas diferentes
-- avaliando a mesma jornada.
CREATE UNIQUE INDEX uk_trm_matricula_aluno_ativa
    ON trm_matricula (aluno_id) WHERE estado = 'ATIVA';

CREATE INDEX ix_trm_matricula_turma ON trm_matricula (turma_id);
