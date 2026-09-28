package br.ufpr.jornadacientifica.identidade.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** O numero de WhatsApp brasileiro (RF83): o que entra valido e o que e recusado. */
class TelefoneWhatsappTest {

    @Test
    void aceitaComMascaraSemMascaraEComOuSemOCodigoDoPais() {
        assertThat(TelefoneWhatsapp.doQueFoiDigitado("+55 (41) 99999-8888").digitos()).isEqualTo("5541999998888");
        assertThat(TelefoneWhatsapp.doQueFoiDigitado("(41) 99999-8888").digitos()).isEqualTo("5541999998888");
        assertThat(TelefoneWhatsapp.doQueFoiDigitado("41999998888").digitos()).isEqualTo("5541999998888");
        assertThat(TelefoneWhatsapp.doQueFoiDigitado("5541999998888").digitos()).isEqualTo("5541999998888");
    }

    @Test
    void aceitaFixoComOitoDigitos() {
        assertThat(TelefoneWhatsapp.doQueFoiDigitado("(41) 3333-4444").digitos()).isEqualTo("554133334444");
    }

    @Test
    void recusaSemDdd() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("99999-8888"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
    }

    @Test
    void recusaComLetras() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("41 9999A-8888"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class)
                .hasMessageContaining("so numeros");
    }

    @Test
    void recusaCurtoDemais() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("41 9999"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
    }

    @Test
    void recusaDddComZero() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("(01) 99999-8888"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
    }

    /** Com 9 digitos e celular, e celular brasileiro comeca com 9. */
    @Test
    void recusaNoveDigitosQueNaoComecamCom9() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("(41) 89999-8888"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
    }

    @Test
    void recusaVazio() {
        assertThatThrownBy(() -> TelefoneWhatsapp.doQueFoiDigitado("  "))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
    }
}
