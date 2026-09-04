package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.CreditoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.Nivel;
import br.ufpr.jornadacientifica.gamificacao.dominio.NotificacaoDeNivel;
import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.Pontuacao;
import br.ufpr.jornadacientifica.gamificacao.infra.CreditoXpRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.NivelRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.NotificacaoDeNivelRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.PontuacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * A REGRA CRITICA do modulo: reaprovar uma etapa ja aprovada NAO concede XP de novo
 * (regra 3 da secao 2 do CLAUDE.md — a aprovacao e reversivel pelo aluno, mas o XP ja
 * concedido nem some nem dobra).
 *
 * A defesa esta no livro-razao (gam_credito_xp), e nao em quem publica o evento. Por
 * isso os testes chamam o servico DIRETO, com o mesmo par (origem, origemId) duas
 * vezes — que e exatamente o que acontece quando o professor aprova a mesma etapa
 * outra vez depois de o aluno reenviar.
 */
class ConcessaoDeXpServiceTest {

    private final CreditoXpRepository creditoXpRepository = mock(CreditoXpRepository.class);
    private final PontuacaoRepository pontuacaoRepository = mock(PontuacaoRepository.class);
    private final NivelRepository nivelRepository = mock(NivelRepository.class);
    private final NotificacaoDeNivelRepository notificacaoDeNivelRepository =
            mock(NotificacaoDeNivelRepository.class);

    private final ConcessaoDeXpService concessaoDeXpService = new ConcessaoDeXpService(
            creditoXpRepository, pontuacaoRepository, nivelRepository, notificacaoDeNivelRepository);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();

    @BeforeEach
    void configurarEscadaDeNiveis() {
        when(nivelRepository.findAllByOrderByNumero()).thenReturn(List.of(
                new Nivel(1, "Iniciante", 0),
                new Nivel(2, "Aprendiz", 70),
                new Nivel(3, "Pesquisador", 200)));
    }

    @Test
    void deveCreditarXpNaPrimeiraAprovacaoDaEtapa() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());

        boolean creditou = concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        assertThat(creditou).isTrue();

        ArgumentCaptor<Pontuacao> captor = ArgumentCaptor.forClass(Pontuacao.class);
        verify(pontuacaoRepository).save(captor.capture());
        assertThat(captor.getValue().getXpTotal()).isEqualTo(20);
        verify(creditoXpRepository).save(any(CreditoXp.class));
    }

    /**
     * O TESTE QUE PROVA A REGRA CRITICA.
     *
     * Cenario real: o aluno teve o Titulo aprovado, ganhou 20 XP, reabriu a etapa
     * (regra 3), reenviou, e o professor aprovou de novo. O segundo credito para na
     * porta — nao grava linha no livro-razao e nao mexe na pontuacao.
     */
    @Test
    void naoDeveCreditarXpDeNovoAoReaprovarEtapaJaAprovada() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(true);

        boolean creditou = concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        assertThat(creditou).isFalse();
        verify(creditoXpRepository, never()).save(any(CreditoXp.class));
        verify(pontuacaoRepository, never()).save(any(Pontuacao.class));
        verify(notificacaoDeNivelRepository, never()).save(any(NotificacaoDeNivel.class));
    }

    /**
     * O mesmo, mas encenando a sequencia inteira num objeto de pontuacao so, para
     * deixar visivel que o total NAO dobra: 20 XP depois da primeira aprovacao,
     * 20 XP ainda depois da segunda.
     */
    @Test
    void deveManterOTotalDeXpAposUmaReaprovacao() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        ArgumentCaptor<Pontuacao> captor = ArgumentCaptor.forClass(Pontuacao.class);
        verify(pontuacaoRepository).save(captor.capture());
        Pontuacao pontuacaoDepoisDaPrimeira = captor.getValue();
        assertThat(pontuacaoDepoisDaPrimeira.getXpTotal()).isEqualTo(20);

        // Segunda aprovacao da MESMA etapa: o livro-razao ja tem a linha.
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(true);
        when(pontuacaoRepository.findByJornadaId(jornadaId))
                .thenReturn(Optional.of(pontuacaoDepoisDaPrimeira));

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        assertThat(pontuacaoDepoisDaPrimeira.getXpTotal()).isEqualTo(20);
    }

    /**
     * A mesma protecao vale para o XP de conclusao de fase: o FaseConcluidaEvent sai
     * de novo toda vez que a fase volta a ficar completa.
     */
    @Test
    void naoDeveCreditarXpDeFaseDuasVezes() {
        UUID faseId = UUID.randomUUID();
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.FASE, faseId))
                .thenReturn(true);

        boolean creditou = concessaoDeXpService.creditar(jornadaId, OrigemDoXp.FASE, faseId, 50);

        assertThat(creditou).isFalse();
        verify(pontuacaoRepository, never()).save(any(Pontuacao.class));
    }

    /**
     * A etapa e a fase sao origens diferentes, entao os dois creditos entram — e o que
     * acontece quando a aprovacao da ultima etapa fecha a fase.
     */
    @Test
    void deveCreditarEtapaEFaseSeparadamente() {
        UUID faseId = UUID.randomUUID();
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.FASE, faseId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        ArgumentCaptor<Pontuacao> captor = ArgumentCaptor.forClass(Pontuacao.class);
        verify(pontuacaoRepository).save(captor.capture());
        Pontuacao pontuacao = captor.getValue();
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.of(pontuacao));

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.FASE, faseId, 50);

        assertThat(pontuacao.getXpTotal()).isEqualTo(70);
    }

    @Test
    void deveNotificarQuandoOCreditoFazSubirDeNivel() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());
        when(notificacaoDeNivelRepository.existsByJornadaIdAndNivelNumero(any(UUID.class), anyInt()))
                .thenReturn(false);

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 70);

        ArgumentCaptor<NotificacaoDeNivel> captor = ArgumentCaptor.forClass(NotificacaoDeNivel.class);
        verify(notificacaoDeNivelRepository).save(captor.capture());
        assertThat(captor.getValue().getNivelNumero()).isEqualTo(2);
        assertThat(captor.getValue().getNivelNome()).isEqualTo("Aprendiz");
    }

    @Test
    void naoDeveNotificarQuandoOCreditoNaoFazSubirDeNivel() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 20);

        verify(notificacaoDeNivelRepository, never()).save(any(NotificacaoDeNivel.class));
    }

    /** Um credito grande pode pular dois degraus, e cada um rende o seu aviso. */
    @Test
    void deveNotificarCadaNivelAtravessadoNumCreditoUnico() {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.ETAPA, etapaId))
                .thenReturn(false);
        when(pontuacaoRepository.findByJornadaId(jornadaId)).thenReturn(Optional.empty());
        when(notificacaoDeNivelRepository.existsByJornadaIdAndNivelNumero(any(UUID.class), anyInt()))
                .thenReturn(false);

        concessaoDeXpService.creditar(jornadaId, OrigemDoXp.ETAPA, etapaId, 250);

        ArgumentCaptor<NotificacaoDeNivel> captor = ArgumentCaptor.forClass(NotificacaoDeNivel.class);
        verify(notificacaoDeNivelRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(NotificacaoDeNivel::getNivelNumero)
                .containsExactly(2, 3);
    }
}
