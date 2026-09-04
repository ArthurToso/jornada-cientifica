package br.ufpr.jornadacientifica.arquivo.dominio;

/**
 * Para que o arquivo foi enviado. Decide duas coisas que sao opostas nos dois casos:
 * quem pode baixar, e se pode ser excluido.
 *
 * A origem e informada por quem chama ArquivoFacade.armazenar, no momento do upload.
 * Ela nao e deduzida de quem referencia o arquivo depois — ver o comentario da
 * migration V10 para a razao (seria uma dependencia circular entre modulos).
 */
public enum OrigemArquivo {

    /**
     * Material que o professor publica na orientacao de uma fase. Qualquer usuario
     * autenticado baixa, e o professor pode excluir.
     */
    ANEXO_ORIENTACAO,

    /**
     * Producao que o aluno entrega (os PDFs de artigos de referencia da Fase 2). So o
     * proprio aluno e os professores baixam, e NINGUEM exclui: faz parte de uma
     * submissao, e o historico e permanente (regra 2).
     */
    PRODUCAO_ALUNO
}
