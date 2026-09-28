-- Telefone de WhatsApp do professor (JC0087, RF83), usado so para o resgate de beneficio
-- pelo link wa.me (JC0088).
--
-- Opcional, e guardado so com digitos e o codigo do pais: 55 + DDD + numero, 12 ou 13
-- digitos (ex.: 5541999998888). A regra completa (DDD sem zero, celular com 9 na frente)
-- mora no dominio, em TelefoneWhatsapp; o CHECK aqui so garante que nada fora do formato
-- entre por outro caminho.
--
-- E dado pessoal (LGPD): nao entra no UsuarioDTO geral, e so chega ao aluno dentro do link
-- de um beneficio que ele ganhou.
ALTER TABLE idt_usuario ADD COLUMN telefone_whatsapp VARCHAR(13);

ALTER TABLE idt_usuario ADD CONSTRAINT ck_idt_usuario_telefone_whatsapp
    CHECK (telefone_whatsapp IS NULL OR telefone_whatsapp ~ '^55[0-9]{10,11}$');
