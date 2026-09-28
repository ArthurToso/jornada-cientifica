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
        String tokenAdulterado = adulterarAssinatura(token);

        assertThatThrownBy(() -> jwtService.validar(tokenAdulterado))
                .isInstanceOf(JwtInvalidoException.class);
    }

    /**
     * Troca um caractere do MEIO da assinatura por outro diferente (JC0092).
     *
     * A versao anterior trocava os dois ultimos caracteres por "xx" e falhava de vez em
     * quando: a assinatura HMAC-SHA256 tem 32 bytes, que em Base64URL ocupam 43
     * caracteres, e o ultimo carrega so 4 bits uteis — os outros 2 o decodificador
     * ignora. Quando a assinatura ja terminava em "x" seguido de w, x, y ou z (mesmos 4
     * bits uteis de "x"), a troca nao mudava byte nenhum e o token "adulterado" passava.
     * Um caractere do meio carrega 6 bits inteiros: trocar por outro sempre muda a
     * assinatura, em toda execucao.
     */
    private static String adulterarAssinatura(String token) {
        int inicioDaAssinatura = token.lastIndexOf('.') + 1;
        int meio = inicioDaAssinatura + (token.length() - inicioDaAssinatura) / 2;
        char original = token.charAt(meio);
        char trocado = 'A';
        if (original == 'A') {
            trocado = 'B';
        }
        return token.substring(0, meio) + trocado + token.substring(meio + 1);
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
