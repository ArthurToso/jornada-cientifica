package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import br.ufpr.jornadacientifica.arquivo.infra.ArquivoRepository;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

@Service
public class ArquivoService {

    private static final String TIPO_CONTEUDO_PADRAO = "application/octet-stream";

    private final ArquivoRepository arquivoRepository;
    private final Path diretorioBase;

    public ArquivoService(
            ArquivoRepository arquivoRepository, @Value("${jornada.arquivos.diretorio}") String diretorio) {
        this.arquivoRepository = arquivoRepository;
        this.diretorioBase = Paths.get(diretorio).toAbsolutePath().normalize();
    }

    /**
     * Grava o arquivo no filesystem e registra o metadado no banco.
     *
     * O nome no disco e o proprio UUID do registro, nao o nome original: isso evita
     * dois problemas de uma vez — colisao entre arquivos de mesmo nome e path traversal
     * (um nome como "../../senha.txt" nao teria como escapar do diretorio base).
     */
    @Transactional
    public ArquivoDTO armazenar(MultipartFile arquivoEnviado, UUID enviadoPor) {
        if (arquivoEnviado.isEmpty()) {
            throw new ArquivoInvalidoException("Arquivo vazio.");
        }

        String nomeOriginal = Optional.ofNullable(arquivoEnviado.getOriginalFilename()).orElse("anexo");
        String tipoConteudo = Optional.ofNullable(arquivoEnviado.getContentType()).orElse(TIPO_CONTEUDO_PADRAO);

        UUID id = UUID.randomUUID();
        Path destino = diretorioBase.resolve(id.toString());
        gravarNoDisco(arquivoEnviado, destino);

        Arquivo arquivo = new Arquivo(
                id, nomeOriginal, destino.toString(), tipoConteudo, arquivoEnviado.getSize(), enviadoPor);
        arquivoRepository.save(arquivo);
        return ArquivoDTO.de(arquivo);
    }

    @Transactional(readOnly = true)
    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoRepository.findById(arquivoId).map(ArquivoDTO::de);
    }

    /** Abre o conteudo do arquivo para download. Quem chama e responsavel por fechar. */
    @Transactional(readOnly = true)
    public InputStream abrirConteudo(UUID arquivoId) {
        Arquivo arquivo = arquivoRepository.findById(arquivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo nao encontrado."));
        Path caminho = Paths.get(arquivo.getCaminhoArmazenamento());
        try {
            return Files.newInputStream(caminho);
        } catch (IOException e) {
            throw new RecursoNaoEncontradoException(
                    "Conteudo do arquivo nao esta mais disponivel no disco.");
        }
    }

    private void gravarNoDisco(MultipartFile arquivoEnviado, Path destino) {
        try {
            Files.createDirectories(diretorioBase);
            arquivoEnviado.transferTo(destino);
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Falha ao gravar o arquivo: " + e.getMessage());
        }
    }
}
