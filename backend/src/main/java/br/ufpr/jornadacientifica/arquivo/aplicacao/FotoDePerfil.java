package br.ufpr.jornadacientifica.arquivo.aplicacao;

import java.io.InputStream;

/**
 * A foto pronta para o controller devolver: o conteudo e o que vai nos cabecalhos. Fica
 * em {@code aplicacao}, e nao em {@code api}, porque nao e JSON nem sai para outro
 * modulo: carrega um InputStream aberto, que o controller entrega ao Spring para ler e
 * fechar.
 */
public record FotoDePerfil(InputStream conteudo, String tipoConteudo, long tamanhoBytes) {
}
