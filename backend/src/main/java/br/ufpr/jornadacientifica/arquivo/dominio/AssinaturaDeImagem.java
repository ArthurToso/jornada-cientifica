package br.ufpr.jornadacientifica.arquivo.dominio;

/**
 * Reconhece PNG e JPEG pelos primeiros bytes do arquivo (a "assinatura" ou "numero
 * magico" do formato), e nao pelo nome nem pelo Content-Type que o navegador declara.
 *
 * <ul>
 *   <li>PNG sempre comeca com os 8 bytes 89 50 4E 47 0D 0A 1A 0A (o 50 4E 47 e "PNG").</li>
 *   <li>JPEG sempre comeca com FF D8 FF.</li>
 * </ul>
 *
 * Funcao pura, sem Spring, para o teste unitario cobrir os dois formatos e os casos
 * recusados.
 */
public final class AssinaturaDeImagem {

    /** Quantos bytes do comeco do arquivo bastam para decidir: os 8 do PNG. */
    public static final int BYTES_NECESSARIOS = 8;

    private static final int[] ASSINATURA_PNG = {0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int[] ASSINATURA_JPEG = {0xFF, 0xD8, 0xFF};

    private AssinaturaDeImagem() {
        // classe de funcoes; nao se instancia
    }

    public static boolean ehPngOuJpeg(byte[] inicio) {
        return comecaCom(inicio, ASSINATURA_PNG) || comecaCom(inicio, ASSINATURA_JPEG);
    }

    /**
     * O {@code & 0xFF} e necessario porque byte em Java tem sinal: o byte 0x89 e lido
     * como -119. A mascara devolve o valor de 0 a 255 que a tabela acima usa.
     */
    private static boolean comecaCom(byte[] inicio, int[] assinatura) {
        if (inicio == null || inicio.length < assinatura.length) {
            return false;
        }
        for (int i = 0; i < assinatura.length; i++) {
            int valor = inicio[i] & 0xFF;
            if (valor != assinatura[i]) {
                return false;
            }
        }
        return true;
    }
}
