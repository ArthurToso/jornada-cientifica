package br.ufpr.jornadacientifica.jornada.dominio;

/**
 * A regra do nome de uma fase ou de uma etapa quando o professor o troca (RF90, JC0130).
 *
 * Mora numa classe propria porque vale igual para {@link Fase} e {@link Etapa}: as duas
 * colunas sao VARCHAR(150) desde a V2. O emblema tem regra parecida, mas mora em outro
 * modulo (gamificacao) e por isso tem a sua propria.
 */
public final class NomeDoCatalogo {

    /** O tamanho de jrn_fase.nome e de jrn_etapa.nome na migration V2. */
    public static final int TAMANHO_MAXIMO = 150;

    private NomeDoCatalogo() {
        // classe de funcoes; nao se instancia
    }

    /**
     * Devolve o nome sem os espacos das pontas. O limite vale para o nome ja limpo:
     * " Introdução " tem 10 caracteres, nao 12.
     *
     * @throws IllegalArgumentException se o nome estiver em branco ou passar do limite
     */
    public static String exigir(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("nome e obrigatorio");
        }
        String limpo = valor.trim();
        if (limpo.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("nome passa de " + TAMANHO_MAXIMO + " caracteres");
        }
        return limpo;
    }
}
