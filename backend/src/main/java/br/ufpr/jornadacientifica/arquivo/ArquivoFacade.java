package br.ufpr.jornadacientifica.arquivo;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code arquivo}. O modulo {@code jornada} usa
 * armazenar() ao publicar a orientacao com anexo e obterMetadado() para descrever o
 * anexo na resposta — o download em si e servido pelo ArquivoController.
 */
@Component
public class ArquivoFacade {

    private final ArquivoService arquivoService;

    public ArquivoFacade(ArquivoService arquivoService) {
        this.arquivoService = arquivoService;
    }

    public ArquivoDTO armazenar(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor);
    }

    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoService.obterMetadado(arquivoId);
    }

    /** Apaga metadado e conteudo. Ver ArquivoService.remover para o alcance disso. */
    public void remover(UUID arquivoId) {
        arquivoService.remover(arquivoId);
    }
}
