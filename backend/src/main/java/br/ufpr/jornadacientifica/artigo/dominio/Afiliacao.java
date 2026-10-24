package br.ufpr.jornadacientifica.artigo.dominio;

/**
 * A universidade da afiliacao do artigo, igual para todo aluno.
 *
 * Fixa, e nao um campo do perfil, por decisao de 24/10/2026: so alunos da UFPR usam a
 * plataforma. Antes o aluno digitava a universidade em Configuracoes. O preview
 * (ArtigoPreviewService) e a exportacao LaTeX (ExportacaoArtigoService) usam esta
 * mesma constante, para os dois nunca divergirem.
 */
public final class Afiliacao {

    public static final String UNIVERSIDADE = "Universidade Federal do Paraná";

    private Afiliacao() {
        // so a constante; nao se instancia
    }
}
