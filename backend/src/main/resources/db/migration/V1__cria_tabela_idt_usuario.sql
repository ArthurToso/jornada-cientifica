CREATE TABLE idt_usuario (
    id                    UUID PRIMARY KEY,
    nome_completo         VARCHAR(150) NOT NULL,
    email_institucional   VARCHAR(150) NOT NULL,
    senha_hash            VARCHAR(255) NOT NULL,
    papel                 VARCHAR(20) NOT NULL,
    criado_em             TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_idt_usuario_email UNIQUE (email_institucional),
    CONSTRAINT ck_idt_usuario_papel CHECK (papel IN ('ALUNO', 'PROFESSOR'))
);
