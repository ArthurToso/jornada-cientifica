package br.ufpr.jornadacientifica.identidade.dominio;

import org.junit.jupiter.api.Test;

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
}
