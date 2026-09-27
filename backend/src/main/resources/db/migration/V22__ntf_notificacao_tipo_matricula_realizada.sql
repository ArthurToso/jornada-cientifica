-- Aviso ao aluno quando e matriculado numa turma (JC0084, RF81): tipo novo na central
-- de notificacoes.
--
-- Mesmo caminho da V21: a V21 ja foi aplicada e nao se edita, entao o CHECK da coluna
-- tipo e recriado com o valor novo, mantendo o nome.
ALTER TABLE ntf_notificacao DROP CONSTRAINT ck_ntf_notificacao_tipo;

ALTER TABLE ntf_notificacao ADD CONSTRAINT ck_ntf_notificacao_tipo
    CHECK (tipo IN ('AVALIACAO_APROVADA', 'AVALIACAO_REVISAO', 'ENTREGA_RECEBIDA', 'MATRICULA_REALIZADA'));
