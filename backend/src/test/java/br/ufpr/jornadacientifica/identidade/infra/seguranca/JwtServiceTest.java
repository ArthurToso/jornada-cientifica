package br.ufpr.jornadacientifica.identidade.infra.seguranca;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste unitario puro (sem contexto Spring) do JwtService, usando jjwt por baixo. */
class JwtServiceTest {

    private static final String SEGREDO = "chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito";

    @Test
    void deveGerarTokenEValidarDeVoltaParaOMesmoUsuario() {
        JwtService jwtService = new JwtService(SEGREDO, 60);
        Usuario usuario = new Usuario("Professor Um", "professor@ufpr.br", "hash", Papel.PROFESSOR);

        String token = jwtService.gerarToken(usuario);
        UsuarioAutenticado autenticado = jwtService.validar(token);

        assertThat(autenticado.id()).isEqualTo(usuario.getId());
        assertThat(autenticado.emailInstitucional()).isEqualTo("professor@ufpr.br");
        assertThat(autenticado.papel()).isEqualTo(Papel.PROFESSOR);
    }

    @Test
    void deveRejeitarTokenComAssinaturaAdulterada() {
        JwtService jwtService = new JwtService(SEGREDO, 60);
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(usuario);
        String tokenAdulterado = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> jwtService.validar(tokenAdulterado))
                .isInstanceOf(JwtInvalidoException.class);
    }

    @Test
    void deveRejeitarTokenAssinadoComSegredoDiferente() {
        JwtService jwtServiceEmissor = new JwtService(SEGREDO, 60);
        JwtService jwtServiceValidador = new JwtService("outro-segredo-completamente-diferente", 60);
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtServiceEmissor.gerarToken(usuario);

        assertThatThrownBy(() -> jwtServiceValidador.validar(token))
                .isInstanceOf(JwtInvalidoException.class);
    }

    @Test
    void deveRejeitarTokenExpirado() {
        JwtService jwtService = new JwtService(SEGREDO, -1);
        Usuario usuario = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        String token = jwtService.gerarToken(usuario);

        assertThatThrownBy(() -> jwtService.validar(token))
                .isInstanceOf(JwtInvalidoException.class)
                .hasMessageContaining("expirado");
    }

    @Test
    void deveRejeitarTokenMalformado() {
        JwtService jwtService = new JwtService(SEGREDO, 60);

        assertThatThrownBy(() -> jwtService.validar("token-sem-tres-partes"))
                .isInstanceOf(JwtInvalidoException.class);
    }
}
