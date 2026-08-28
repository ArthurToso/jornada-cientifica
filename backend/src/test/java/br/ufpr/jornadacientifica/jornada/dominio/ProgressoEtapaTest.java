package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProgressoEtapaTest {

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();

    @Test
    void deveComecarNaoIniciadaSemXpConcedidoESemDataDeInicio() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.NAO_INICIADA);
        assertThat(progresso.isXpConcedido()).isFalse();
        assertThat(progresso.getIniciadaEm()).isNull();
    }

    @Test
    void naoDevePermitirCriarSemJornadaIdOuEtapaId() {
        assertThatThrownBy(() -> new ProgressoEtapa(null, etapaId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ProgressoEtapa(jornadaId, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void registrarEnvioDeveIrParaEmAnaliseEPreencherDataDeInicio() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);

        progresso.registrarEnvio();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(progresso.getIniciadaEm()).isNotNull();
    }

    @Test
    void registrarEnvioDeNovoNaoDeveTrocarADataDeInicioOriginal() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();
        Instant primeiraDataDeInicio = progresso.getIniciadaEm();

        progresso.registrarEnvio();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(progresso.getIniciadaEm()).isEqualTo(primeiraDataDeInicio);
    }

    @Test
    void aprovarAPartirDeEmAnaliseDeveIrParaAprovadaERetornarPrimeiraAprovacao() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();

        boolean primeiraAprovacao = progresso.aprovar();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.APROVADA);
        assertThat(progresso.isXpConcedido()).isTrue();
        assertThat(primeiraAprovacao).isTrue();
    }

    @Test
    void naoDevePermitirAprovarForaDeEmAnalise() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);

        assertThatThrownBy(progresso::aprovar)
                .isInstanceOf(TransicaoInvalidaException.class);
    }

    @Test
    void solicitarRevisaoAPartirDeEmAnaliseDeveIrParaRevisaoNecessaria() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();

        progresso.solicitarRevisao();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.REVISAO_NECESSARIA);
    }

    @Test
    void naoDevePermitirSolicitarRevisaoForaDeEmAnalise() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);

        assertThatThrownBy(progresso::solicitarRevisao)
                .isInstanceOf(TransicaoInvalidaException.class);
    }

    /**
     * Regra explicitamente citada na secao 10 do CLAUDE.md: "A transicao
     * APROVADA -> EM_ANALISE ... precisa ter teste."
     */
    @Test
    void reenvioAposAprovadaDeveVoltarParaEmAnaliseSemAlterarXpJaConcedido() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();
        progresso.aprovar();

        progresso.registrarEnvio();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(progresso.isXpConcedido()).isTrue();
    }

    /**
     * Regra 3: XP nao e concedido de novo na reaprovacao. O flag xpConcedido, uma vez
     * true, permanece true — a segunda aprovacao retorna primeiraAprovacao=false.
     */
    @Test
    void reaprovacaoNaoDeveContarComoPrimeiraAprovacaoDeNovo() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();
        progresso.aprovar();
        progresso.registrarEnvio();

        boolean segundaAprovacao = progresso.aprovar();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.APROVADA);
        assertThat(progresso.isXpConcedido()).isTrue();
        assertThat(segundaAprovacao).isFalse();
    }

    @Test
    void reenvioAposRevisaoNecessariaDeveVoltarParaEmAnalise() {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapaId);
        progresso.registrarEnvio();
        progresso.solicitarRevisao();

        progresso.registrarEnvio();

        assertThat(progresso.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
    }
}
