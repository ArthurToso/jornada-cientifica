package br.ufpr.jornadacientifica.identidade.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioTest {

    @Test
    void deveCriarUsuarioComIdGeradoEDataDeCriacaoPreenchida() {
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        assertThat(usuario.getId()).isNotNull();
        assertThat(usuario.getNomeCompleto()).isEqualTo("Aluno Um");
        assertThat(usuario.getEmailInstitucional()).isEqualTo("aluno1@ufpr.br");
        assertThat(usuario.getSenhaHash()).isEqualTo("hash");
        assertThat(usuario.getPapel()).isEqualTo(Papel.ALUNO);
        assertThat(usuario.getCriadoEm()).isNotNull();
    }

    @Test
    void naoDevePermitirCriarUsuarioSemPapel() {
        assertThatThrownBy(() -> new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void naoDevePermitirCriarUsuarioSemEmail() {
        assertThatThrownBy(() -> new Usuario("Aluno Um", null, "hash", Papel.ALUNO))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveGuardarOEmailEmMinusculasESemEspacoNasPontas() {
        Usuario usuario = new Usuario("Ana Maria Silva", "  Ana.Silva@UFPR.br  ", "hash", Papel.ALUNO);

        assertThat(usuario.getEmailInstitucional()).isEqualTo("ana.silva@ufpr.br");
    }

    @Test
    void deveTrocarOHashDaSenha() {
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash-antigo", Papel.ALUNO);

        usuario.trocarSenha("hash-novo");

        assertThat(usuario.getSenhaHash()).isEqualTo("hash-novo");
    }

    @Test
    void naoDevePermitirTrocarASenhaPorNulo() {
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash-antigo", Papel.ALUNO);

        assertThatThrownBy(() -> usuario.trocarSenha(null))
                .isInstanceOf(NullPointerException.class);

        assertThat(usuario.getSenhaHash()).isEqualTo("hash-antigo");
    }

    @Test
    void deveNormalizarOMesmoEmailEscritoDeJeitosDiferentesParaOMesmoTexto() {
        String comMaiusculas = Usuario.normalizarEmail("Ana.Silva@UFPR.br");
        String comEspacos = Usuario.normalizarEmail(" ana.silva@ufpr.br ");

        assertThat(comMaiusculas).isEqualTo(comEspacos);
    }

    // --- telefone de WhatsApp (RF83) ---

    @Test
    void professorCadastraETiraOTelefoneDeWhatsapp() {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);

        professor.definirTelefoneWhatsapp(TelefoneWhatsapp.doQueFoiDigitado("(41) 99999-8888"));
        assertThat(professor.getTelefoneWhatsapp()).isEqualTo("5541999998888");

        professor.removerTelefoneWhatsapp();
        assertThat(professor.getTelefoneWhatsapp()).isNull();
    }

    @Test
    void alunoNaoTemTelefoneDeWhatsapp() {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        assertThatThrownBy(() -> aluno.definirTelefoneWhatsapp(TelefoneWhatsapp.doQueFoiDigitado("41999998888")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(aluno.getTelefoneWhatsapp()).isNull();
    }

    // --- foto de perfil (JC0064) -----------------------------------------------

    @Test
    void trocarFotoDevolveAAnteriorParaSerApagada() {
        Usuario usuario = new Usuario("Ana Souza", "ana@ufpr.br", "hash", Papel.ALUNO);
        UUID primeira = UUID.randomUUID();
        UUID segunda = UUID.randomUUID();

        assertThat(usuario.trocarFoto(primeira)).isNull();
        assertThat(usuario.trocarFoto(segunda)).isEqualTo(primeira);
        assertThat(usuario.getFotoArquivoId()).isEqualTo(segunda);
    }

    @Test
    void removerFotoDevolveAQueEstavaEZeraOCampo() {
        Usuario usuario = new Usuario("Ana Souza", "ana@ufpr.br", "hash", Papel.ALUNO);
        UUID foto = UUID.randomUUID();
        usuario.trocarFoto(foto);

        assertThat(usuario.removerFoto()).isEqualTo(foto);
        assertThat(usuario.getFotoArquivoId()).isNull();
        assertThat(usuario.removerFoto()).isNull();
    }

    // --- alterar o nome (RF57) ------------------------------------------------

    @Test
    void alterarNomeGuardaONomeSemEspacosNasPontas() {
        Usuario professor = new Usuario("Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);

        professor.alterarNome("  Ana Maria Souza  ");

        assertThat(professor.getNomeCompleto()).isEqualTo("Ana Maria Souza");
    }

    @Test
    void alterarNomeRecusaNomeEmBranco() {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        assertThatThrownBy(() -> aluno.alterarNome("   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(aluno.getNomeCompleto()).isEqualTo("Aluno Um");
    }

    /** RF60: trocar o nome nao toca no e-mail institucional. */
    @Test
    void alterarNomeNaoMudaOEmail() {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        aluno.alterarNome("Aluno Renomeado");

        assertThat(aluno.getEmailInstitucional()).isEqualTo("aluno1@ufpr.br");
    }
}
