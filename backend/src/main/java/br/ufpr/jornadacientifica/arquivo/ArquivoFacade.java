package br.ufpr.jornadacientifica.arquivo;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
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

    /**
     * origem e obrigatoria e nao tem valor padrao de proposito: quem sobe o arquivo e
     * o unico que sabe se aquilo e material do professor ou producao do aluno, e as
     * duas coisas tem regras opostas de download e de exclusao (ver OrigemArquivo).
     */
    public ArquivoDTO armazenar(MultipartFile arquivo, UUID enviadoPor, OrigemArquivo origem) {
        return arquivoService.armazenar(arquivo, enviadoPor, origem);
    }

    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoService.obterMetadado(arquivoId);
    }

    /** Apaga metadado e conteudo. So anexo de orientacao — ver ArquivoService.remover. */
    public void remover(UUID arquivoId) {
        arquivoService.remover(arquivoId);
    }
}
