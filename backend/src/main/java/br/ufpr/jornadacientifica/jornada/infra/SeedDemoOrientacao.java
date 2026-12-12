package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

/**
 * Orientacao da Fase 1 ja publicada pela professora, com o PDF de apoio anexado.
 *
 * O texto e o anexo entram pelo OrientacaoService e pela ArquivoFacade — os mesmos
 * caminhos que o controller usa quando a professora publica pela tela. Nao ha INSERT
 * direto em lugar nenhum: se uma regra mudar, a carga de demonstracao quebra junto,
 * em vez de produzir um estado que a aplicacao nao saberia criar.
 */
@Component
@Profile("local & demo")
@Order(20)
public class SeedDemoOrientacao implements ApplicationRunner {

    private static final String EMAIL_PROFESSORA = "profa@ufpr.br";
    /**
     * Dois anexos de proposito: desde a V8 uma orientacao aceita varios, e a
     * apresentacao precisa mostrar a lista com mais de um item.
     */
    private static final String[][] ANEXOS = {
        {"demo/orientacao-fase1.pdf", "como-escrever-um-titulo-cientifico.pdf"},
        {"demo/checklist-do-titulo.pdf", "checklist-do-titulo.pdf"},
    };

    /** Texto escrito pelo professor orientador no sistema em 11/12/2026, copiado do banco. */
    private static final String TEXTO_DA_ORIENTACAO = """
            Bem-vindo à primeira fase da sua jornada.

            Nesta etapa, iremos aprender como fazer um título de um artigo científico. Você é convidado a ser um aprendiz de título. Isto significa que você terá a visão de como elaborar um título atraente, bem coeso o qual precisa ter a idéia total da proposta do artigo.
            """;

    private final OrientacaoService orientacaoService;
    private final OrientacaoRepository orientacaoRepository;
    private final FaseRepository faseRepository;
    private final ArquivoFacade arquivoFacade;
    private final IdentidadeFacade identidadeFacade;

    public SeedDemoOrientacao(
            OrientacaoService orientacaoService,
            OrientacaoRepository orientacaoRepository,
            FaseRepository faseRepository,
            ArquivoFacade arquivoFacade,
            IdentidadeFacade identidadeFacade) {
        this.orientacaoService = orientacaoService;
        this.orientacaoRepository = orientacaoRepository;
        this.faseRepository = faseRepository;
        this.arquivoFacade = arquivoFacade;
        this.identidadeFacade = identidadeFacade;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        Optional<UUID> faseId = faseRepository.findByOrdem(1).map(fase -> fase.getId());
        Optional<UsuarioDTO> professora = identidadeFacade.obterUsuarioPorEmail(EMAIL_PROFESSORA);
        if (faseId.isEmpty() || professora.isEmpty()) {
            return;
        }

        // So publica se a fase ainda nao tem orientacao. publicar() sobrescreve o texto
        // no lugar, e este seed roda a cada subida do backend: sem a guarda, o texto que
        // o professor editou pela tela voltaria ao padrao a cada reinicio.
        boolean faseJaTemOrientacao = orientacaoRepository.findByFaseId(faseId.get()).isPresent();
        if (!faseJaTemOrientacao) {
            orientacaoService.publicar(faseId.get(), TEXTO_DA_ORIENTACAO.strip());
        }

        // Sem esta guarda, cada restart gravaria mais uma copia dos PDFs no disco e
        // mais linhas em arq_arquivo. O texto pode ser reescrito a vontade (publicar
        // sobrescreve no lugar); anexo, nao — cada chamada cria um arquivo novo.
        if (!orientacaoService.listarAnexos(faseId.get()).isEmpty()) {
            return;
        }

        for (String[] anexo : ANEXOS) {
            byte[] conteudo = new ClassPathResource(anexo[0]).getContentAsByteArray();
            ArquivoDTO arquivo = arquivoFacade.armazenar(
                    new AnexoEmMemoria(anexo[1], "application/pdf", conteudo),
                    professora.get().id(),
                    OrigemArquivo.ANEXO_ORIENTACAO);
            orientacaoService.anexar(faseId.get(), arquivo.id());
        }
    }

    /**
     * Adaptador de byte[] para MultipartFile.
     *
     * A ArquivoFacade recebe MultipartFile porque o unico produtor de arquivo hoje e o
     * upload HTTP do professor. Aqui o conteudo vem do classpath, entao envelopamos os
     * bytes nessa interface em vez de abrir um segundo caminho de gravacao no modulo
     * arquivo — a carga de demonstracao nao e motivo suficiente para ampliar o
     * contrato publico de um modulo.
     */
    private static final class AnexoEmMemoria implements MultipartFile {

        private final String nome;
        private final String tipoConteudo;
        private final byte[] conteudo;

        private AnexoEmMemoria(String nome, String tipoConteudo, byte[] conteudo) {
            this.nome = nome;
            this.tipoConteudo = tipoConteudo;
            this.conteudo = conteudo;
        }

        @Override
        public String getName() {
            return "anexo";
        }

        @Override
        public String getOriginalFilename() {
            return nome;
        }

        @Override
        public String getContentType() {
            return tipoConteudo;
        }

        @Override
        public boolean isEmpty() {
            return conteudo.length == 0;
        }

        @Override
        public long getSize() {
            return conteudo.length;
        }

        @Override
        public byte[] getBytes() {
            return conteudo;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(conteudo);
        }

        @Override
        public void transferTo(Path destino) throws IOException {
            Files.write(destino, conteudo);
        }

        @Override
        public void transferTo(java.io.File destino) throws IOException {
            try (OutputStream saida = Files.newOutputStream(destino.toPath())) {
                saida.write(conteudo);
            }
        }
    }
}
