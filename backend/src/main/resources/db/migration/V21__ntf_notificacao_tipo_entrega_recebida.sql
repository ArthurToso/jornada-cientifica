-- Aviso ao professor quando o aluno envia uma entrega (JC0083, RF80): tipo novo na
-- central de notificacoes.
--
-- A V20 ja foi aplicada e nao se edita (CLAUDE.md, migrations), entao o CHECK da coluna
-- tipo e recriado aqui com o valor novo. O nome do CHECK continua o mesmo, para a
-- proxima migration de tipo seguir o mesmo caminho.
ALTER TABLE ntf_notificacao DROP CONSTRAINT ck_ntf_notificacao_tipo;

ALTER TABLE ntf_notificacao ADD CONSTRAINT ck_ntf_notificacao_tipo
    CHECK (tipo IN ('AVALIACAO_APROVADA', 'AVALIACAO_REVISAO', 'ENTREGA_RECEBIDA'));
