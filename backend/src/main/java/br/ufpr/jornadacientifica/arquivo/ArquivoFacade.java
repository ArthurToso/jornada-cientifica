package br.ufpr.jornadacientifica.arquivo;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

@Component
public class ArquivoFacade {

    private final ArquivoService arquivoService;

    public ArquivoFacade(ArquivoService arquivoService) {
        this.arquivoService = arquivoService;
    }

    public ArquivoDTO armazenar(MultipartFile arquivo, UUID enviadoPor, OrigemArquivo origem) {
        return arquivoService.armazenar(arquivo, enviadoPor, origem);
    }

    public ArquivoDTO armazenarAnexoDeBeneficio(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor, OrigemArquivo.ANEXO_BENEFICIO);
    }

    public ArquivoDTO armazenarMaterialDaBiblioteca(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor, OrigemArquivo.MATERIAL_BIBLIOTECA);
    }

    public ArquivoDTO armazenarImagemDaProducao(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor, OrigemArquivo.PRODUCAO_ALUNO);
    }

    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoService.obterMetadado(arquivoId);
    }

    public InputStream abrirConteudo(UUID arquivoId) {
        return arquivoService.abrirConteudo(arquivoId);
    }

    public void remover(UUID arquivoId) {
        arquivoService.remover(arquivoId);
    }
}
