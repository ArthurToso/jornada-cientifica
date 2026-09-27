-- Aviso de subida de nivel no sino (JC0086, RF36): tipo novo na central de
-- notificacoes. Mesmo caminho da V21 e da V22: o CHECK da coluna tipo e recriado com o
-- valor novo, mantendo o nome.
ALTER TABLE ntf_notificacao DROP CONSTRAINT ck_ntf_notificacao_tipo;

ALTER TABLE ntf_notificacao ADD CONSTRAINT ck_ntf_notificacao_tipo
    CHECK (tipo IN ('AVALIACAO_APROVADA', 'AVALIACAO_REVISAO', 'ENTREGA_RECEBIDA', 'MATRICULA_REALIZADA',
                    'NIVEL_ALCANCADO'));
