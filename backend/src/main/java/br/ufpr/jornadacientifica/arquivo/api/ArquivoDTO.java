package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;

import java.util.UUID;

/**
 * Metadado publico de um arquivo. O conteudo e servido por GET /api/arquivos/{id}.
 *
 * enviadoPor faz parte do contrato porque quem consome precisa dele para decidir
 * autorizacao: o modulo `submissao` recusa uma submissao que referencie PDF de outro
 * aluno.
 */
public record ArquivoDTO(
        UUID id, String nomeOriginal, String tipoConteudo, long tamanhoBytes, UUID enviadoPor) {

    public static ArquivoDTO de(Arquivo arquivo) {
        return new ArquivoDTO(
                arquivo.getId(),
                arquivo.getNomeOriginal(),
                arquivo.getTipoConteudo(),
                arquivo.getTamanhoBytes(),
                arquivo.getEnviadoPor());
    }
}
