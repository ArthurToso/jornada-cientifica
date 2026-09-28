package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.jornada.api.evento.FaseConcluidaEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Beneficio nao retroativo (RF77): so a PRIMEIRA conclusao da fase concede, e quem diz
 * que e a primeira e o livro-razao de XP.
 */
class OuvinteDeFaseConcluidaTest {

    private final ConcessaoDeXpService xp = mock(ConcessaoDeXpService.class);
    private final ConcessaoDeEmblemaService emblema = mock(ConcessaoDeEmblemaService.class);
    private final ConcessaoDeBeneficioService beneficios = mock(ConcessaoDeBeneficioService.class);
    private final OuvinteDeFaseConcluida ouvinte = new OuvinteDeFaseConcluida(xp, emblema, beneficios);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();
    private final FaseConcluidaEvent evento =
            new FaseConcluidaEvent(jornadaId, faseId, 1, "Aprendiz de Título", 50, Instant.now());

    @Test
    void primeiraConclusaoConcedeOsBeneficios() {
        when(xp.creditar(jornadaId, OrigemDoXp.FASE, faseId, 50)).thenReturn(true);

        ouvinte.aoConcluirFase(evento);

        verify(beneficios).concederPelaFase(jornadaId, faseId, "Aprendiz de Título");
    }

    /**
     * O cenario da issue: o aluno concluiu a fase em agosto, o professor cadastra um
     * beneficio em setembro, e em outubro o aluno reabre e reaprova uma etapa — o
     * evento chega de novo, mas o credito da fase ja existe. Ele NAO ganha.
     */
    @Test
    void reaprovacaoNaoConcedeBeneficioCadastradoDepois() {
        when(xp.creditar(jornadaId, OrigemDoXp.FASE, faseId, 50)).thenReturn(false);

        ouvinte.aoConcluirFase(evento);

        verify(beneficios, never()).concederPelaFase(any(), any(), any());
    }

    /** O emblema continua com a defesa propria, e sai nos dois casos (ADR-005). */
    @Test
    void emblemaContinuaSendoConferidoMesmoNaReaprovacao() {
        when(xp.creditar(jornadaId, OrigemDoXp.FASE, faseId, 50)).thenReturn(false);

        ouvinte.aoConcluirFase(evento);

        verify(emblema).concederPelaFase(jornadaId, 1);
    }
}
