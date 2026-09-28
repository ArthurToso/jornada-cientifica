package br.ufpr.jornadacientifica.arquivo;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.io.InputStream;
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

    /**
     * Guarda o anexo de um beneficio (JC0080). Metodo proprio, e nao armazenar() com a
     * origem, para a gamificacao nao precisar importar arquivo.dominio.OrigemArquivo:
     * nenhum modulo importa o dominio de outro (CLAUDE.md secao 5).
     */
    public ArquivoDTO armazenarAnexoDeBeneficio(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor, OrigemArquivo.ANEXO_BENEFICIO);
    }

    /** Armazena material da Biblioteca sem expor o enum de origem a outro modulo. */
    public ArquivoDTO armazenarMaterialDaBiblioteca(MultipartFile arquivo, UUID enviadoPor) {
        return arquivoService.armazenar(arquivo, enviadoPor, OrigemArquivo.MATERIAL_BIBLIOTECA);
    }

    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoService.obterMetadado(arquivoId);
    }

    public InputStream abrirConteudo(UUID arquivoId) {
        return arquivoService.abrirConteudo(arquivoId);
    }

    /** Apaga metadado e conteudo de material removivel publicado por professor. */
    public void remover(UUID arquivoId) {
        arquivoService.remover(arquivoId);
    }
}
