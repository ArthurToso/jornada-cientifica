package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import br.ufpr.jornadacientifica.arquivo.dominio.AssinaturaDeImagem;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.arquivo.infra.ArquivoRepository;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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

    private static final Logger LOG = LoggerFactory.getLogger(ArquivoService.class);
    private static final String TIPO_CONTEUDO_PADRAO = "application/octet-stream";

    /** Foto de perfil: ate 2 MB (decisao de 14/10/2026). */
    static final long TAMANHO_MAXIMO_DA_FOTO = 2L * 1024 * 1024;

    private final ArquivoRepository arquivoRepository;
    private final TurmaFacade turmaFacade;
    private final Path diretorioBase;

    public ArquivoService(
            ArquivoRepository arquivoRepository,
            TurmaFacade turmaFacade,
            @Value("${jornada.arquivos.diretorio}") String diretorio) {
        this.arquivoRepository = arquivoRepository;
        this.turmaFacade = turmaFacade;
        this.diretorioBase = Paths.get(diretorio).toAbsolutePath().normalize();
    }

    /**
     * Grava o arquivo no filesystem e registra o metadado no banco.
     *
     * O nome no disco e o proprio UUID do registro, nao o nome original: isso evita
     * dois problemas de uma vez — colisao entre arquivos de mesmo nome e path traversal
     * (um nome como "../../senha.txt" nao teria como escapar do diretorio base).
     *
     * O banco guarda SO esse nome, relativo a pasta configurada (jornada.arquivos.diretorio),
     * e nao o caminho absoluto (JC0051). Com o absoluto, um backup restaurado em outra
     * maquina, outra pasta ou num servidor Linux deixaria todas as fichas apontando para
     * um lugar que nao existe. Quem monta o caminho completo e caminhoNoDisco.
     */
    @Transactional
    public ArquivoDTO armazenar(MultipartFile arquivoEnviado, UUID enviadoPor, OrigemArquivo origem) {
        if (arquivoEnviado.isEmpty()) {
            throw new ArquivoInvalidoException("Arquivo vazio.");
        }

        String nomeOriginal = Optional.ofNullable(arquivoEnviado.getOriginalFilename()).orElse("anexo");
        String tipoConteudo = Optional.ofNullable(arquivoEnviado.getContentType()).orElse(TIPO_CONTEUDO_PADRAO);

        UUID id = UUID.randomUUID();
        String nomeNoDisco = id.toString();
        Path destino = diretorioBase.resolve(nomeNoDisco);
        gravarNoDisco(arquivoEnviado, destino);

        Arquivo arquivo = new Arquivo(
                id,
                nomeOriginal,
                nomeNoDisco,
                tipoConteudo,
                arquivoEnviado.getSize(),
                enviadoPor,
                origem);
        try {
            arquivoRepository.save(arquivo);
        } catch (RuntimeException erro) {
            apagarDoDisco(destino);
            throw erro;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        apagarAposTransacao(destino);
                    }
                }
            });
        }
        return ArquivoDTO.de(arquivo);
    }

    /**
     * Guarda a foto de perfil depois de conferir tamanho e formato (JC0064).
     *
     * <p>O formato e conferido nos primeiros bytes do arquivo, a "assinatura" que todo
     * PNG e todo JPEG tem no comeco, e nao so no tipo declarado pelo navegador
     * (Content-Type). O tipo declarado e so um texto que o cliente manda: um script
     * renomeado para foto.png passaria por ele, mas nao pela assinatura.
     */
    @Transactional
    public ArquivoDTO armazenarFotoDePerfil(MultipartFile arquivoEnviado, UUID usuarioId) {
        if (arquivoEnviado.isEmpty()) {
            throw new ArquivoInvalidoException("Arquivo vazio.");
        }
        if (arquivoEnviado.getSize() > TAMANHO_MAXIMO_DA_FOTO) {
            throw new ArquivoInvalidoException("A foto passa de 2 MB.");
        }
        byte[] inicio = lerInicio(arquivoEnviado);
        if (!AssinaturaDeImagem.ehPngOuJpeg(inicio)) {
            throw new ArquivoInvalidoException("A foto precisa ser PNG ou JPEG.");
        }
        return armazenar(arquivoEnviado, usuarioId, OrigemArquivo.FOTO_PERFIL);
    }

    @Transactional(readOnly = true)
    public Optional<ArquivoDTO> obterMetadado(UUID arquivoId) {
        return arquivoRepository.findById(arquivoId).map(ArquivoDTO::de);
    }

    /**
     * Autorizacao de download. A regra em si mora na entidade
     * (Arquivo.podeSerBaixadoPor) — aqui carregamos o registro e resolvemos o vinculo
     * que a entidade nao tem como resolver sozinha.
     *
     * "Professor" nao basta desde que o modulo {@code turma} existe: tem que ser
     * professor de uma turma do AUTOR do arquivo, que e quem enviou (regra 6, e o
     * fechamento da simplificacao do ADR-003, 3.b).
     *
     * A TurmaFacade e chamada aqui, e nao dentro da entidade, porque entidade JPA nao
     * recebe injecao de dependencia. A direcao arquivo -> turma nao fecha ciclo:
     * {@code turma} nao conhece {@code arquivo}.
     */
    @Transactional(readOnly = true)
    public boolean podeSerBaixadoPor(UUID arquivoId, UUID usuarioId, boolean ehProfessor) {
        Optional<Arquivo> arquivo = arquivoRepository.findById(arquivoId);
        if (arquivo.isEmpty()) {
            return false;
        }

        boolean ehProfessorDoAutor = ehProfessor
                && turmaFacade.professorEnsinaAluno(usuarioId, arquivo.get().getEnviadoPor());

        return arquivo.get().podeSerBaixadoPor(usuarioId, ehProfessorDoAutor);
    }

    /**
     * Apaga o arquivo de vez: a linha do metadado E o conteudo no disco.
     *
     * Chamado quando o professor exclui material que publicou. Producoes entregues pelo
     * aluno fazem parte de uma submissao, e o historico e permanente (regra 2). Quem
     * decide isso e Arquivo.podeSerExcluido().
     *
     * A exclusao fisica ocorre apos o commit para que um rollback nao deixe um
     * registro apontando para um arquivo ausente. Silencioso quando o id nao existe.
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

        // O arquivo fisico so sai depois do commit. Um rollback preserva o arquivo
        // apontado pelo banco; falha na exclusao deixa apenas um arquivo orfao.
        arquivoRepository.delete(arquivo.get());
        Path caminho = caminhoNoDisco(arquivo.get());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    apagarAposTransacao(caminho);
                }
            });
        } else {
            apagarDoDisco(caminho);
        }
    }

    /** Abre o conteudo do arquivo para download. Quem chama e responsavel por fechar. */
    @Transactional(readOnly = true)
    public InputStream abrirConteudo(UUID arquivoId) {
        Arquivo arquivo = arquivoRepository.findById(arquivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo nao encontrado."));
        Path caminho = caminhoNoDisco(arquivo);
        try {
            return Files.newInputStream(caminho);
        } catch (IOException e) {
            throw new RecursoNaoEncontradoException(
                    "Conteudo do arquivo nao esta mais disponivel no disco.");
        }
    }

    /**
     * O caminho completo do arquivo: a pasta configurada mais o nome guardado na ficha
     * (JC0051). E o unico lugar que junta os dois.
     */
    private Path caminhoNoDisco(Arquivo arquivo) {
        return diretorioBase.resolve(arquivo.getCaminhoArmazenamento());
    }

    private void apagarDoDisco(Path caminho) {
        try {
            Files.deleteIfExists(caminho);
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Falha ao apagar o arquivo: " + e.getMessage());
        }
    }

    private void apagarAposTransacao(Path caminho) {
        try {
            apagarDoDisco(caminho);
        } catch (ArquivoInvalidoException erro) {
            LOG.warn("Falha ao limpar arquivo fisico apos transacao: {}", caminho, erro);
        }
    }

    /** Os primeiros bytes do arquivo, o suficiente para a assinatura de imagem. */
    private byte[] lerInicio(MultipartFile arquivoEnviado) {
        try (InputStream entrada = arquivoEnviado.getInputStream()) {
            return entrada.readNBytes(AssinaturaDeImagem.BYTES_NECESSARIOS);
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Falha ao ler o arquivo: " + e.getMessage());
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
