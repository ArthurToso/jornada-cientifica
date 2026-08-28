package br.ufpr.jornadacientifica.identidade.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Usuario da plataforma: aluno ou professor. Cadastro e feito apenas via seed
 * nesta etapa do projeto — nao ha cadastro publico, troca de senha ou edicao de perfil.
 */
@Entity
@Table(name = "idt_usuario")
public class Usuario {

    @Id
    private UUID id;

    @Column(name = "nome_completo", nullable = false)
    private String nomeCompleto;

    @Column(name = "email_institucional", nullable = false, unique = true)
    private String emailInstitucional;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false)
    private Papel papel;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Usuario() {
        // exigido pelo JPA
    }

    public Usuario(String nomeCompleto, String emailInstitucional, String senhaHash, Papel papel) {
        this.id = UUID.randomUUID();
        this.nomeCompleto = Objects.requireNonNull(nomeCompleto, "nomeCompleto e obrigatorio");
        this.emailInstitucional = Objects.requireNonNull(emailInstitucional, "emailInstitucional e obrigatorio");
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash e obrigatorio");
        this.papel = Objects.requireNonNull(papel, "papel e obrigatorio");
        this.criadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmailInstitucional() {
        return emailInstitucional;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Papel getPapel() {
        return papel;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
