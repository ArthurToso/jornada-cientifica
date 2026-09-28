-- Resgate de beneficio pelo WhatsApp (JC0088, RF84): o professor liga, por beneficio,
-- o botao que abre o WhatsApp dele com a mensagem de resgate pronta.
--
-- Padrao falso: os beneficios que ja existem continuam como estavam. A opcao pode ser
-- ligada e desligada a qualquer momento, mesmo depois da primeira concessao (decisao de
-- 28/09/2026): ela muda so como o aluno combina o resgate, nao o que ele ganhou.
ALTER TABLE gam_beneficio ADD COLUMN resgate_por_whatsapp BOOLEAN NOT NULL DEFAULT FALSE;
