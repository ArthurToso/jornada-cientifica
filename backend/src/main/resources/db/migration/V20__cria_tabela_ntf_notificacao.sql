-- Central de notificacoes dentro do sistema (JC0043, RF79, ADR-010). Tabela do modulo
-- notificacao, que so escuta eventos: nenhum outro modulo le ou escreve aqui.
--
-- destinatario_id e o id do usuario (idt_usuario), SEM foreign key: tabelas de modulos
-- diferentes nao se ligam por FK (CLAUDE.md secao 5). origem_id e o que gerou a
-- notificacao (na avaliacao, a submissao avaliada), tambem sem FK pelo mesmo motivo.
--
-- titulo, texto e link sao gravados na criacao: abrir o sino nao consulta outro modulo,
-- e a notificacao continua dizendo o que aconteceu mesmo que a etapa mude de nome.
--
-- lida_em nula significa nao lida. Guardar a data, e nao um booleano, deixa registrado
-- quando o aviso foi visto, sem custo a mais.
CREATE TABLE ntf_notificacao (
    id              UUID PRIMARY KEY,
    destinatario_id UUID         NOT NULL,
    tipo            VARCHAR(40)  NOT NULL,
    titulo          VARCHAR(150) NOT NULL,
    texto           VARCHAR(500) NOT NULL,
    link            VARCHAR(300) NOT NULL,
    origem_id       UUID         NOT NULL,
    lida_em         TIMESTAMPTZ,
    criada_em       TIMESTAMPTZ  NOT NULL,

    -- Um evento repetido nao duplica o aviso. O service confere antes de gravar; esta
    -- restricao segura o caso raro de dois eventos iguais chegando ao mesmo tempo.
    CONSTRAINT uk_ntf_notificacao_origem UNIQUE (destinatario_id, tipo, origem_id),
    CONSTRAINT ck_ntf_notificacao_tipo CHECK (tipo IN ('AVALIACAO_APROVADA', 'AVALIACAO_REVISAO'))
);

-- O sino pergunta "quantas nao lidas?" a cada 60 segundos, para cada usuario logado.
CREATE INDEX ix_ntf_notificacao_destinatario_lida ON ntf_notificacao (destinatario_id, lida_em);
