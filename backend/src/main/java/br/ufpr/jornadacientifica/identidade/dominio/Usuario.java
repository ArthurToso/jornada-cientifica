package br.ufpr.jornadacientifica.identidade.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Usuario da plataforma: aluno ou professor. O cadastro publico cria apenas ALUNO;
 * conta de professor continua vindo por carga administrativa. Edicao de perfil ainda
 * nao existe; a troca de senha entrou em trocarSenha.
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

    /**
     * So digitos, com o 55 (ver TelefoneWhatsapp). Nulo quando nao cadastrado. Nao sai no
     * UsuarioDTO: e dado pessoal e so chega ao aluno no link de um beneficio (JC0088).
     */
    @Column(name = "telefone_whatsapp")
    private String telefoneWhatsapp;

    @Column(name = "curso")
    private String curso;

    // A coluna idt_usuario.universidade (V35) ficou sem uso em 24/10/2026: so alunos da
    // UFPR usam a plataforma, e a afiliacao do artigo e fixa (artigo/dominio/Afiliacao).
    // Ela nao e mapeada aqui; o ddl-auto validate so confere as colunas mapeadas. Pode
    // ser apagada por uma migration futura.

    /**
     * Id do arquivo da foto de perfil, no modulo arquivo (JC0064, ADR-013). So o UUID,
     * sem FK nem relacionamento JPA: arq_arquivo e de outro modulo (ADR-007). Nulo =
     * sem foto.
     */
    @Column(name = "foto_arquivo_id")
    private UUID fotoArquivoId;

    protected Usuario() {
        // exigido pelo JPA
    }

    public Usuario(String nomeCompleto, String emailInstitucional, String senhaHash, Papel papel) {
        Objects.requireNonNull(emailInstitucional, "emailInstitucional e obrigatorio");
        this.id = UUID.randomUUID();
        this.nomeCompleto = Objects.requireNonNull(nomeCompleto, "nomeCompleto e obrigatorio");
        this.emailInstitucional = normalizarEmail(emailInstitucional);
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash e obrigatorio");
        this.papel = Objects.requireNonNull(papel, "papel e obrigatorio");
        this.criadoEm = Instant.now();
    }

    /**
     * Forma canonica de um e-mail institucional: sem espaco nas pontas e em minusculas.
     *
     * Existe porque a unique constraint uk_idt_usuario_email e o findByEmailInstitucional
     * comparam texto byte a byte. Sem normalizar, "Ana@ufpr.br" e "ana@ufpr.br" seriam
     * duas contas diferentes, e quem se cadastrasse com maiuscula nao conseguiria entrar
     * digitando minuscula. Toda entrada de e-mail — cadastro e login — passa por aqui.
     */
    public static String normalizarEmail(String emailInstitucional) {
        return emailInstitucional.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Troca a senha do usuario (RF59).
     *
     * Recebe o hash pronto, e nao a senha digitada: a entidade nao conhece
     * PasswordEncoder, e nenhuma senha em claro entra aqui. Quem confere a senha atual
     * e gera o hash novo e UsuarioService.alterarSenha.
     *
     * Note o que este metodo NAO faz: nao invalida os tokens ja emitidos. Um JWT gerado
     * antes da troca continua valido ate expirar, porque nao ha revogacao no projeto. A
     * senha antiga deixa de servir para entrar, que e a garantia do requisito.
     */
    public void trocarSenha(String novoSenhaHash) {
        this.senhaHash = Objects.requireNonNull(novoSenhaHash, "novoSenhaHash e obrigatorio");
    }

    /**
     * Cadastra ou troca o telefone de WhatsApp (RF83). So professor tem: e o contato para
     * o resgate de beneficio. O endpoint ja so aceita professor; a guarda aqui impede o
     * estado incoerente por outro caminho.
     */
    public void definirTelefoneWhatsapp(TelefoneWhatsapp telefone) {
        if (papel != Papel.PROFESSOR) {
            throw new IllegalStateException("So professor cadastra telefone de WhatsApp.");
        }
        this.telefoneWhatsapp = Objects.requireNonNull(telefone, "telefone e obrigatorio").digitos();
    }

    public void removerTelefoneWhatsapp() {
        this.telefoneWhatsapp = null;
    }

    /**
     * Troca o nome completo (RF57). Vale para aluno e professor.
     *
     * Os modulos que mostram o nome (turma, avaliacao, comunidade, artigo) o leem pela
     * IdentidadeFacade na hora, entao passam a mostrar o novo sozinhos. As notificacoes
     * ja gravadas continuam com o nome antigo: o texto delas e fixado na criacao
     * (ADR-010). O JWT nao carrega o nome, entao nao precisa ser reemitido.
     *
     * O e-mail institucional nao tem metodo de troca, de proposito (RF60).
     */
    public void alterarNome(String novoNomeCompleto) {
        Objects.requireNonNull(novoNomeCompleto, "nomeCompleto e obrigatorio");
        String aparado = novoNomeCompleto.trim();
        if (aparado.isEmpty()) {
            throw new IllegalArgumentException("nomeCompleto nao pode ficar em branco");
        }
        this.nomeCompleto = aparado;
    }

    /** O curso que aparece na afiliacao do artigo. So aluno tem. */
    public void definirPerfilAcademico(String curso) {
        if (papel != Papel.ALUNO) {
            throw new IllegalStateException("So aluno cadastra perfil academico.");
        }
        this.curso = curso.trim();
    }

    /**
     * Passa a usar a foto nova e devolve a anterior (nula se nao havia), para quem chama
     * apagar o arquivo antigo e nao deixar orfao no disco. RF58.
     */
    public UUID trocarFoto(UUID novaFotoArquivoId) {
        Objects.requireNonNull(novaFotoArquivoId, "novaFotoArquivoId e obrigatorio");
        UUID anterior = this.fotoArquivoId;
        this.fotoArquivoId = novaFotoArquivoId;
        return anterior;
    }

    /** Tira a foto e devolve o id dela (nulo se nao havia), para apagar o arquivo. */
    public UUID removerFoto() {
        UUID anterior = this.fotoArquivoId;
        this.fotoArquivoId = null;
        return anterior;
    }

    public UUID getFotoArquivoId() {
        return fotoArquivoId;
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

    /** Nulo quando nao cadastrado. */
    public String getTelefoneWhatsapp() {
        return telefoneWhatsapp;
    }

    public String getCurso() {
        return curso;
    }

}
