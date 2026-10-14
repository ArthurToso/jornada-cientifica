package br.ufpr.jornadacientifica.arquivo.dominio;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class AssinaturaDeImagemTest {

    static final byte[] INICIO_PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    static final byte[] INICIO_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10, 0x4A, 0x46};

    @Test
    void reconhecePng() {
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(INICIO_PNG)).isTrue();
    }

    @Test
    void reconheceJpeg() {
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(INICIO_JPEG)).isTrue();
    }

    /** O caso que justifica olhar os bytes: um texto com nome e Content-Type de foto. */
    @Test
    void recusaTextoQueFingeSerImagem() {
        byte[] script = "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8);

        assertThat(AssinaturaDeImagem.ehPngOuJpeg(script)).isFalse();
    }

    @Test
    void recusaPdfEGif() {
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);
        byte[] gif = "GIF89a..".getBytes(StandardCharsets.US_ASCII);

        assertThat(AssinaturaDeImagem.ehPngOuJpeg(pdf)).isFalse();
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(gif)).isFalse();
    }

    @Test
    void recusaArquivoCurtoDemaisOuNulo() {
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(new byte[] {(byte) 0xFF, (byte) 0xD8})).isFalse();
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(new byte[0])).isFalse();
        assertThat(AssinaturaDeImagem.ehPngOuJpeg(null)).isFalse();
    }
}
