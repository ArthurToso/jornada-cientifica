package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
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
    public ArquivoDTO armazenar(MultipartFile arquivoEnviado, UUID enviadoPor, OrigemArquivo origem) {
        if (arquivoEnviado.isEmpty()) {
            throw new ArquivoInvalidoException("Arquivo vazio.");
        }

        String nomeOriginal = Optional.ofNullable(arquivoEnviado.getOriginalFilename()).orElse("anexo");
        String tipoConteudo = Optional.ofNullable(arquivoEnviado.getContentType()).orElse(TIPO_CONTEUDO_PADRAO);

        UUID id = UUID.randomUUID();
        Path destino = diretorioBase.resolve(id.toString());
        gravarNoDisco(arquivoEnviado, destino);

        Arquivo arquivo = new Arquivo(
                id,
                nomeOriginal,
                destino.toString(),
                tipoConteudo,
                arquivoEnviado.getSize(),
                enviadoPor,
                origem);
        arquivoRepository.save(arquivo);
        return ArquivoDTO.de(arquivo);
    }

    @Transactional(readOnly = true)
    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoRepository.findById(arquivoId).map(ArquivoDTO::de);
    }

    /**
     * Autorizacao de download. A regra em si mora na entidade
     * (Arquivo.podeSerBaixadoPor) — aqui so carregamos o registro para perguntar.
     */
    @Transactional(readOnly = true)
    public boolean podeSerBaixadoPor(UUID arquivoId, UUID usuarioId, boolean ehProfessor) {
        Optional<Arquivo> arquivo = arquivoRepository.findById(arquivoId);
        if (arquivo.isEmpty()) {
            return false;
        }
        return arquivo.get().podeSerBaixadoPor(usuarioId, ehProfessor);
    }

    /**
     * Apaga o arquivo de vez: a linha do metadado E o conteudo no disco.
     *
     * Chamado quando o professor exclui um anexo da orientacao. So anexo de orientacao
     * pode ser apagado: producao entregue pelo aluno faz parte de uma submissao, e o
     * historico e permanente (regra 2). Quem decide isso e Arquivo.podeSerExcluido().
     *
     * Silencioso quando o id nao existe: excluir duas vezes seguidas (dois cliques,
     * duas abas) nao deve virar erro para quem chamou.
     */
    @Transactional
    public void remover(UUID arquivoId) {
        Optional<Arquivo> arquivo = arquivoRepository.findById(arquivoId);
        if (arquivo.isEmpty()) {
            return;
        }
        if (!arquivo.get().podeSerExcluido()) {
            throw new ArquivoInvalidoException(
                    "Este arquivo faz parte de uma submissao e nao pode ser excluido.");
        }

        // O registro sai primeiro: se apagar o disco falhar, a transacao desfaz o
        // delete da linha e o sistema continua consistente. A ordem inversa deixaria
        // uma linha apontando para um arquivo que nao existe mais.
        arquivoRepository.delete(arquivo.get());
        apagarDoDisco(Paths.get(arquivo.get().getCaminhoArmazenamento()));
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

    private void apagarDoDisco(Path caminho) {
        try {
            Files.deleteIfExists(caminho);
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Falha ao apagar o arquivo: " + e.getMessage());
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
