package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final SubmissaoService submissaoService = new SubmissaoService(submissaoRepository, jornadaFacade);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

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
        Submissao submissaoAnterior = new Submissao(jornadaId, etapaId, 3, "Versao anterior", alunoId);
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

    @Test
    void deveRejeitarTipoDeProducaoAindaNaoSuportado() {
        EtapaDTO etapaArquivos =
                new EtapaDTO(etapaId, UUID.randomUUID(), "Fundamentacao", "ARQUIVOS", null, null, 30);
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(etapaArquivos));

        assertThatThrownBy(() -> submissaoService.registrarSubmissao(jornadaId, etapaId, alunoId, "Conteudo"))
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
        Submissao versao2 = new Submissao(jornadaId, etapaId, 2, "Versao 2", alunoId);
        Submissao versao1 = new Submissao(jornadaId, etapaId, 1, "Versao 1", alunoId);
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
        Submissao aprovada = new Submissao(jornadaId, etapaId, 2, "Titulo aprovado", alunoId);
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
        Submissao maisRecente = new Submissao(jornadaId, etapaId, 3, "Ultima tentativa", alunoId);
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
}
