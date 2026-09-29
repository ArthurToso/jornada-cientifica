package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.artigo.ArtigoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoRegistradaEvent;
import br.ufpr.jornadacientifica.submissao.dominio.ConteudoRicoInvalidoException;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.FormatoConteudo;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.ArquivoDaSubmissaoRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste de aplicacao com os colaboradores mockados na mao (Mockito.mock, sem contexto
 * Spring) — mesmo espirito de "sem Spring" do teste de dominio, so que aqui a regra
 * de negocio (calculo de numeroVersao, validacao de conteudo) atravessa repository e
 * Facade, entao nao da pra testar via entidade pura.
 */
class SubmissaoServiceTest {

    private final SubmissaoRepository submissaoRepository = mock(SubmissaoRepository.class);
    private final ArquivoDaSubmissaoRepository arquivoDaSubmissaoRepository =
            mock(ArquivoDaSubmissaoRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
    private final ArtigoFacade artigoFacade = mock(ArtigoFacade.class);
    private final VerificacaoVinculoProfessorAluno verificacaoVinculo = mock(VerificacaoVinculoProfessorAluno.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    // ObjectMapper real, e nao mock: e uma biblioteca de serializacao sem estado nem
    // efeito colateral — mocka-lo so obrigaria a reimplementar o parser de JSON no teste.
    private final SubmissaoService submissaoService = new SubmissaoService(
            submissaoRepository,
            arquivoDaSubmissaoRepository,
            jornadaFacade,
            arquivoFacade,
            artigoFacade,
            new ObjectMapper(),
            verificacaoVinculo,
            identidadeFacade,
            eventPublisher);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();

    private EtapaDTO etapaTextoCurto;

    @BeforeEach
    void configurarEtapaPadrao() {
        etapaTextoCurto = new EtapaDTO(etapaId, UUID.randomUUID(), "Titulo do Artigo", "TEXTO_CURTO", 10, 200, 20);
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaTextoCurto));
    }

    @Test
    void deveComecarComNumeroVersaoUmQuandoNaoHaSubmissaoAnterior() {
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());

        SubmissaoDTO resultado = submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Meu Titulo");

        assertThat(resultado.numeroVersao()).isEqualTo(1);
    }

    @Test
    void deveIncrementarNumeroVersaoAPartirDaUltimaSubmissao() {
        Submissao submissaoAnterior = Submissao.deTextoCurto(jornadaId, etapaId, 3, "Versao anterior", alunoId);
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(submissaoAnterior));

        SubmissaoDTO resultado = submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Novo Titulo");

        assertThat(resultado.numeroVersao()).isEqualTo(4);
    }

    @Test
    void deveRegistrarEnvioNaJornadaFacadeDentroDaMesmaChamada() {
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());

        submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Meu Titulo");

        verify(jornadaFacade).registrarEnvio(jornadaId, etapaId);
    }

    @Test
    void deveLancarRecursoNaoEncontradoQuandoEtapaNaoExiste() {
        UUID etapaInexistente = UUID.randomUUID();
        when(jornadaFacade.obterEtapa(etapaInexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissao(jornadaId, etapaInexistente, alunoId, "Conteudo"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    /** Enviar texto para uma etapa que espera PDFs nao pode passar, e vice-versa. */
    @Test
    void deveRejeitarTextoEmEtapaQueEsperaArquivos() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));

        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Conteudo"))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    @Test
    void deveRejeitarArquivosEmEtapaQueEsperaTexto() {
        assertThatThrownBy(() -> submissaoService.registrarSubmissaoDeArquivos(
                jornadaId, etapaId, alunoId, List.of(UUID.randomUUID())))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    @Test
    void deveRejeitarConteudoAbaixoDoTamanhoMinimo() {
        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "curto"))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    @Test
    void deveRejeitarConteudoAcimaDoTamanhoMaximo() {
        String conteudoMuitoLongo = "x".repeat(201);

        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, conteudoMuitoLongo))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    @Test
    void listarHistoricoDeveDelegarParaORepositoryOrdenadoPorVersaoDecrescente() {
        Submissao versao2 = Submissao.deTextoCurto(jornadaId, etapaId, 2, "Versao 2", alunoId);
        Submissao versao1 = Submissao.deTextoCurto(jornadaId, etapaId, 1, "Versao 1", alunoId);
        when(submissaoRepository.findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(List.of(versao2, versao1));

        List<SubmissaoDTO> historico = submissaoService.listarHistorico(jornadaId, etapaId);

        assertThat(historico).hasSize(2);
        assertThat(historico.get(0).numeroVersao()).isEqualTo(2);
        assertThat(historico.get(1).numeroVersao()).isEqualTo(1);
    }

    /**
     * Regra 4, primeiro caso: existe submissao aprovada, entao o valor do momento e o
     * conteudo dela — mesmo que o aluno ja tenha enviado uma versao mais nova depois
     * (que ainda esta EM_ANALISE).
     */
    @Test
    void valorDoMomentoDeveSerAAprovadaMaisRecenteQuandoExisteAlguma() {
        Submissao aprovada = Submissao.deTextoCurto(jornadaId, etapaId, 2, "Titulo aprovado", alunoId);
        when(submissaoRepository.buscarComDecisaoMaisRecentesPrimeiro(eq(jornadaId), eq(etapaId), eq(Decisao.APROVADO), any(Limit.class)))
                .thenReturn(List.of(aprovada));

        Optional<SubmissaoDTO> resultado = submissaoService.valorDoMomento(jornadaId, etapaId);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().conteudo()).isEqualTo("Titulo aprovado");
    }

    /**
     * Regra 4, segundo caso: nenhuma submissao aprovada ainda, entao cai para a mais
     * recente enviada.
     */
    @Test
    void valorDoMomentoDeveCairParaAMaisRecenteEnviadaQuandoNenhumaFoiAprovada() {
        Submissao maisRecente = Submissao.deTextoCurto(jornadaId, etapaId, 3, "Ultima tentativa", alunoId);
        when(submissaoRepository.buscarComDecisaoMaisRecentesPrimeiro(eq(jornadaId), eq(etapaId), eq(Decisao.APROVADO), any(Limit.class)))
                .thenReturn(List.of());
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(maisRecente));

        Optional<SubmissaoDTO> resultado = submissaoService.valorDoMomento(jornadaId, etapaId);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().conteudo()).isEqualTo("Ultima tentativa");
    }

    @Test
    void valorDoMomentoDeveSerVazioQuandoNaoHaNenhumaSubmissao() {
        when(submissaoRepository.buscarComDecisaoMaisRecentesPrimeiro(eq(jornadaId), eq(etapaId), eq(Decisao.APROVADO), any(Limit.class)))
                .thenReturn(List.of());
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());

        Optional<SubmissaoDTO> resultado = submissaoService.valorDoMomento(jornadaId, etapaId);

        assertThat(resultado).isEmpty();
    }

    // --- submissao de arquivos (Fase 2) ------------------------------------

    /**
     * Numa etapa do tipo ARQUIVOS, tamanhoMinimo e tamanhoMaximo contam ARQUIVOS e nao
     * caracteres — ver o comentario em SubmissaoService.validarArquivos.
     */
    private EtapaDTO etapaDeArquivos() {
        return new EtapaDTO(etapaId, UUID.randomUUID(), "Artigos de Referência", "ARQUIVOS", 3, 10, 40);
    }

    private ArquivoDTO pdfDoAluno(String nome) {
        return new ArquivoDTO(UUID.randomUUID(), nome, "application/pdf", 1024L, alunoId);
    }

    private List<UUID> registrarPdfs(ArquivoDTO... pdfs) {
        List<UUID> ids = new java.util.ArrayList<>();
        for (ArquivoDTO pdf : pdfs) {
            when(arquivoFacade.obterMetadado(pdf.id())).thenReturn(Optional.of(pdf));
            ids.add(pdf.id());
        }
        return ids;
    }

    @Test
    void deveRegistrarSubmissaoDeArquivosComOsPdfsNaOrdemEnviada() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());
        List<UUID> ids = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"), pdfDoAluno("c.pdf"));

        SubmissaoDTO resultado =
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, ids);

        assertThat(resultado.numeroVersao()).isEqualTo(1);
        assertThat(resultado.formato()).isEqualTo("ARQUIVOS");
        assertThat(resultado.conteudo()).isNull();
        assertThat(resultado.arquivos()).extracting(ArquivoDTO::nomeOriginal)
                .containsExactly("a.pdf", "b.pdf", "c.pdf");
    }

    /**
     * Regras 1 e 3: reenviar nunca sobrescreve, sempre vira a versao seguinte, e o
     * envio leva a etapa de volta para EM_ANALISE — o mesmo registrarEnvio do texto.
     * Vale igual para arquivos, inclusive quando a etapa ja estava APROVADA.
     */
    @Test
    void reenvioDeArquivosDeveCriarNovaVersaoEAvisarAJornada() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        Submissao anterior = Submissao.deArquivos(jornadaId, etapaId, 2, alunoId);
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(anterior));
        List<UUID> ids = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"), pdfDoAluno("c.pdf"));

        SubmissaoDTO resultado =
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, ids);

        assertThat(resultado.numeroVersao()).isEqualTo(3);
        verify(jornadaFacade).registrarEnvio(jornadaId, etapaId);
    }

    @Test
    void deveRejeitarQuantidadeDeArquivosAbaixoDoMinimoDaEtapa() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        List<UUID> apenasDois = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"));

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, apenasDois))
                .isInstanceOf(ConteudoInvalidoException.class)
                .hasMessageContaining("3");
    }

    /**
     * A contagem e checada antes de olhar cada arquivo, por isso os ids aqui nao precisam
     * de metadado registrado: a recusa acontece antes de o service perguntar ao modulo
     * arquivo por eles.
     */
    @Test
    void deveRejeitarQuantidadeDeArquivosAcimaDoMaximoDaEtapa() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        List<UUID> onzeArquivos = new java.util.ArrayList<>();
        for (int i = 0; i < 11; i++) {
            onzeArquivos.add(UUID.randomUUID());
        }

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, onzeArquivos))
                .isInstanceOf(ConteudoInvalidoException.class)
                .hasMessageContaining("10");
    }

    @Test
    void deveRejeitarArquivoQueNaoEhPdf() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        ArquivoDTO docx = new ArquivoDTO(
                UUID.randomUUID(), "resumo.docx", "application/vnd.openxmlformats", 2048L, alunoId);
        List<UUID> ids = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"), docx);

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, ids))
                .isInstanceOf(ConteudoInvalidoException.class)
                .hasMessageContaining("resumo.docx");
    }

    /**
     * Regra 6. Sem esta checagem um aluno anexaria o PDF de outro a propria submissao
     * so adivinhando o UUID, e passaria a ve-lo pelo historico da etapa dele.
     */
    @Test
    void deveRejeitarArquivoEnviadoPorOutroAluno() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        UUID outroAluno = UUID.randomUUID();
        ArquivoDTO pdfAlheio =
                new ArquivoDTO(UUID.randomUUID(), "alheio.pdf", "application/pdf", 1024L, outroAluno);
        List<UUID> ids = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"), pdfAlheio);

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, ids))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    @Test
    void deveRejeitarOMesmoArquivoRepetidoNaMesmaSubmissao() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        ArquivoDTO pdf = pdfDoAluno("a.pdf");
        List<UUID> comRepetido = registrarPdfs(pdf, pdfDoAluno("b.pdf"));
        comRepetido.add(pdf.id());

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, comRepetido))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    // --- submissao de texto rico (Fase 2) -----------------------------------

    /** Minimo 10 e maximo 200 CARACTERES, contados sobre o texto e nao sobre o Delta. */
    private EtapaDTO etapaDeTextoRico() {
        return new EtapaDTO(etapaId, UUID.randomUUID(), "Introdução", "TEXTO_RICO", 10, 200, 60);
    }

    private String delta(String texto) {
        return "{\"ops\":[{\"insert\":\"" + texto + "\"}]}";
    }

    @Test
    void deveRegistrarSubmissaoDeTextoRicoGuardandoODeltaInteiro() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());
        String conteudo = delta("Uma introducao com tamanho suficiente.");

        SubmissaoDTO resultado = submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, conteudo);

        assertThat(resultado.formato()).isEqualTo("TEXTO_RICO");
        assertThat(resultado.conteudo()).isEqualTo(conteudo);
    }

    @Test
    void recusaCitacaoDeOutroAlunoAntesDeGravarVersao() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));
        UUID referenciaId = UUID.randomUUID();
        String conteudo = "{\"ops\":[{\"insert\":\"Uma introducao \"},"
                + "{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"" + referenciaId + "\"}}]}";
        doThrow(new RequisicaoInvalidaException("Referência indisponível."))
                .when(artigoFacade).validarReferencias(alunoId, Set.of(referenciaId));

        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, conteudo))
                .isInstanceOf(RequisicaoInvalidaException.class);
        verify(submissaoRepository, never()).save(any());
    }

    /**
     * O caso que justifica a escolha por Delta ter custado uma extracao de texto: o
     * JSON tem folgadamente mais de 10 caracteres, mas o que o aluno escreveu tem 3.
     * Contar conteudo.length() faria esta submissao passar.
     */
    @Test
    void deveAplicarOMinimoSobreOTextoEscritoENaoSobreOTamanhoDoJson() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));
        String jsonGrandeTextoPequeno = delta("Ola");
        assertThat(jsonGrandeTextoPequeno.length()).isGreaterThan(10);

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, jsonGrandeTextoPequeno))
                .isInstanceOf(ConteudoInvalidoException.class)
                .hasMessageContaining("10");
    }

    @Test
    void deveAplicarOMaximoSobreOTextoEscrito() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, delta("x".repeat(201))))
                .isInstanceOf(ConteudoInvalidoException.class);
    }

    /** A toolbar restringe a tela; so o servidor restringe o dado. */
    @Test
    void deveRecusarFormatacaoForaDaToolbar() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));
        String comCor = "{\"ops\":[{\"insert\":\"Um texto longo o bastante\","
                + "\"attributes\":{\"color\":\"#ff0000\"}}]}";

        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, comCor))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void deveRecusarConteudoQueNaoEhDeltaNumaEtapaDeTextoRico() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeTextoRico()));

        assertThatThrownBy(() ->
                submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "texto solto, sem Delta"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    /** RF80: toda entrega avisa o professor da turma ativa do aluno, com nome e versao. */
    @Test
    void entregaDeTextoPublicaORegistroComProfessorENomeDoAluno() {
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(Submissao.deTextoCurto(jornadaId, etapaId, 1, "Primeiro titulo", alunoId)));
        when(verificacaoVinculo.professorQueAvalia(alunoId)).thenReturn(Optional.of(professorId));
        when(identidadeFacade.obterUsuario(alunoId))
                .thenReturn(Optional.of(new UsuarioDTO(alunoId, "Ana Souza", "ana@ufpr.br", "ALUNO")));

        SubmissaoDTO resultado = submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Meu Titulo");

        SubmissaoRegistradaEvent evento = registroPublicado();
        assertThat(evento.submissaoId()).isEqualTo(resultado.id());
        assertThat(evento.professorId()).isEqualTo(professorId);
        assertThat(evento.alunoNome()).isEqualTo("Ana Souza");
        assertThat(evento.etapaNome()).isEqualTo("Titulo do Artigo");
        assertThat(evento.numeroVersao()).isEqualTo(2);
    }

    @Test
    void entregaDeArquivosTambemPublicaORegistro() {
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaDeArquivos()));
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());
        when(verificacaoVinculo.professorQueAvalia(alunoId)).thenReturn(Optional.of(professorId));
        List<UUID> ids = registrarPdfs(pdfDoAluno("a.pdf"), pdfDoAluno("b.pdf"), pdfDoAluno("c.pdf"));

        submissaoService.registrarSubmissaoDeArquivos(jornadaId, etapaId, alunoId, ids);

        SubmissaoRegistradaEvent evento = registroPublicado();
        assertThat(evento.professorId()).isEqualTo(professorId);
        assertThat(evento.etapaNome()).isEqualTo("Artigos de Referência");
        assertThat(evento.numeroVersao()).isEqualTo(1);
    }

    /** Sem turma ativa nao ha quem avaliar (ADR-006 secao 5): o professor vai nulo. */
    @Test
    void alunoSemTurmaPublicaORegistroSemProfessor() {
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.empty());
        when(verificacaoVinculo.professorQueAvalia(alunoId)).thenReturn(Optional.empty());

        submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Meu Titulo");

        assertThat(registroPublicado().professorId()).isNull();
    }

    private SubmissaoRegistradaEvent registroPublicado() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue()).isInstanceOf(SubmissaoRegistradaEvent.class);
        return (SubmissaoRegistradaEvent) captor.getValue();
    }
}
