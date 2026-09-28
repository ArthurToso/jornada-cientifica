package br.ufpr.jornadacientifica.identidade.dominio;

import java.util.Objects;

/**
 * Telefone de WhatsApp brasileiro, ja validado (RF83). E um "value object": so existe
 * valido, e a regra do numero mora num lugar so.
 *
 * Guarda so digitos, com o 55 na frente: 55 + DDD (2 digitos, sem zero) + numero (8
 * digitos, ou 9 comecando por 9, o celular). E o formato que o link wa.me espera
 * (JC0088) e que o CHECK da V30 exige.
 *
 * So Brasil, por decisao de 28/09/2026: o professor da UFPR tem numero brasileiro, e a
 * mascara da tela e a do Brasil.
 */
public record TelefoneWhatsapp(String digitos) {

    private static final String PAIS = "55";

    public TelefoneWhatsapp {
        Objects.requireNonNull(digitos, "digitos e obrigatorio");
        if (!digitos.matches("^55[1-9]{2}([0-9]{8}|9[0-9]{8})$")) {
            throw new TelefoneWhatsappInvalidoException("Telefone de WhatsApp invalido: " + digitos);
        }
    }

    /**
     * Le o numero como o professor digitou: com ou sem mascara, com ou sem o +55.
     * "+55 (41) 99999-8888", "41 99999-8888" e "5541999998888" viram o mesmo telefone.
     */
    public static TelefoneWhatsapp doQueFoiDigitado(String digitado) {
        if (digitado == null || digitado.isBlank()) {
            throw new TelefoneWhatsappInvalidoException("Informe o telefone de WhatsApp.");
        }
        // Letra no meio nao e mascara: e um numero errado, e nao se conserta sozinho.
        if (!digitado.matches("^[0-9+()\\-.\\s]+$")) {
            throw new TelefoneWhatsappInvalidoException("O telefone deve ter so numeros.");
        }

        String soDigitos = digitado.replaceAll("[^0-9]", "");
        String nacional = soDigitos;
        if (soDigitos.startsWith(PAIS) && (soDigitos.length() == 12 || soDigitos.length() == 13)) {
            nacional = soDigitos.substring(2);
        }

        if (nacional.length() != 10 && nacional.length() != 11) {
            throw new TelefoneWhatsappInvalidoException(
                    "Informe o DDD e o numero, com 8 ou 9 digitos. Ex.: (41) 99999-8888.");
        }
        if (nacional.charAt(0) == '0' || nacional.charAt(1) == '0') {
            throw new TelefoneWhatsappInvalidoException("DDD invalido.");
        }
        if (nacional.length() == 11 && nacional.charAt(2) != '9') {
            throw new TelefoneWhatsappInvalidoException("Celular com 9 digitos deve comecar com 9.");
        }
        return new TelefoneWhatsapp(PAIS + nacional);
    }
}
