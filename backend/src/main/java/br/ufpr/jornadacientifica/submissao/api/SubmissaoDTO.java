package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * formato diz como ler o resto: com TEXTO_CURTO ou TEXTO_RICO a producao esta em
 * conteudo e arquivos vem vazia; com ARQUIVOS e o contrario — conteudo e nulo.
 */
public record SubmissaoDTO(
        UUID id,
        UUID jornadaId,
        UUID etapaId,
        int numeroVersao,
        String formato,
        String conteudo,
        int tamanhoCaracteres,
        List<ArquivoDTO> arquivos,
        Instant enviadaEm,
        UUID enviadaPor) {

    /** Para submissoes de texto, que nao tem arquivo nenhum. */
    public static SubmissaoDTO de(Submissao submissao) {
        return de(submissao, List.of());
    }

    public static SubmissaoDTO de(Submissao submissao, List<ArquivoDTO> arquivos) {
        return new SubmissaoDTO(
                submissao.getId(),
                submissao.getJornadaId(),
                submissao.getEtapaId(),
                submissao.getNumeroVersao(),
                submissao.getFormato().name(),
                submissao.getConteudo(),
                submissao.getTamanhoCaracteres(),
                arquivos,
                submissao.getEnviadaEm(),
                submissao.getEnviadaPor());
    }
}
