package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;

import java.util.UUID;

/** Metadado publico de um arquivo. O conteudo e servido por GET /api/arquivos/{id}. */
public record ArquivoDTO(UUID id, String nomeOriginal, String tipoConteudo, long tamanhoBytes) {

    public static ArquivoDTO de(Arquivo arquivo) {
        return new ArquivoDTO(
                arquivo.getId(), arquivo.getNomeOriginal(), arquivo.getTipoConteudo(), arquivo.getTamanhoBytes());
    }
}
