package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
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
    private static final String RECURSO_PDF = "demo/orientacao-fase1.pdf";
    private static final String NOME_DO_ANEXO = "como-escrever-um-titulo-cientifico.pdf";

    private static final String TEXTO_DA_ORIENTACAO = """
            Bem-vindo à primeira fase da sua jornada.

            O título é a porta de entrada do seu artigo: é a primeira — e muitas vezes \
            a única — parte que editores, revisores e leitores vão ler. Um trabalho \
            excelente com um título fraco simplesmente não é encontrado.

            Um bom título científico costuma responder a quatro perguntas, sem \
            necessariamente responder a todas: o que foi estudado, em que recorte \
            (população, contexto, período), com que método, e qual a relação central \
            encontrada. Prefira o termo técnico consagrado na sua área ao termo \
            coloquial, e desconfie de qualquer título com mais de 20 palavras.

            Leia o material em anexo antes de escrever. Depois, na tarefa desta fase, \
            envie o título do seu artigo. Eu vou ler cada envio pessoalmente e devolver \
            com feedback — se eu pedir revisão, você reescreve e envia de novo, quantas \
            vezes for preciso. O histórico de todas as suas versões fica registrado.

            Profa. Dra. Helena Marques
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

        // Sem esta guarda, cada restart gravaria mais uma copia do PDF no disco e mais
        // uma linha em arq_arquivo — a orientacao em si e sobrescrita, o anexo nao.
        if (jaTemAnexo(faseId.get())) {
            return;
        }

        byte[] pdf = new ClassPathResource(RECURSO_PDF).getContentAsByteArray();
        ArquivoDTO anexo = arquivoFacade.armazenar(
                new AnexoEmMemoria(NOME_DO_ANEXO, "application/pdf", pdf), professora.get().id());

        orientacaoService.publicarComAnexo(faseId.get(), TEXTO_DA_ORIENTACAO.strip(), anexo.id());
    }

    private boolean jaTemAnexo(UUID faseId) {
        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(faseId);
        return orientacao.isPresent() && orientacao.get().getAnexoArquivoId() != null;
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
