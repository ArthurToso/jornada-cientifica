package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.BeneficioConcedidoEvent;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** A concessao em si (RF77): os ativos do professor atual, uma vez por aluno. */
class ConcessaoDeBeneficioServiceTest {

    private final BeneficioRepository beneficioRepository = mock(BeneficioRepository.class);
    private final BeneficioConcedidoRepository concedidoRepository = mock(BeneficioConcedidoRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final ConcessaoDeBeneficioService service = new ConcessaoDeBeneficioService(
            beneficioRepository, concedidoRepository, jornadaFacade, turmaFacade, eventPublisher);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    @BeforeEach
    void configurar() {
        when(jornadaFacade.obterJornadaPorId(jornadaId))
                .thenReturn(Optional.of(new JornadaDTO(jornadaId, alunoId, Instant.now())));
        when(turmaFacade.professorDoAluno(alunoId)).thenReturn(Optional.of(professorId));
    }

    @Test
    void concedeTodosOsAtivosDoProfessorParaAFase() {
        Beneficio ponto = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto.");
        Beneficio orientacao = new Beneficio(professorId, faseId, "Orientação", "Trinta minutos.");
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of(ponto, orientacao));

        int concedidos = service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título");

        assertThat(concedidos).isEqualTo(2);
        ArgumentCaptor<BeneficioConcedido> captor = ArgumentCaptor.forClass(BeneficioConcedido.class);
        verify(concedidoRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(BeneficioConcedido::getBeneficioId)
                .containsExactly(ponto.getId(), orientacao.getId());
        assertThat(captor.getAllValues()).extracting(BeneficioConcedido::getAlunoId).containsOnly(alunoId);
    }

    /** Evento repetido: o que ja foi dado nao e dado de novo. */
    @Test
    void naoConcedeDeNovoOQueOAlunoJaTem() {
        Beneficio ponto = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto.");
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of(ponto));
        when(concedidoRepository.existsByBeneficioIdAndAlunoId(ponto.getId(), alunoId)).thenReturn(true);

        assertThat(service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título")).isZero();
        verify(concedidoRepository, never()).save(any(BeneficioConcedido.class));
    }

    /**
     * O repositorio so devolve os ATIVOS: o desativado nem chega aqui. O teste deixa
     * explicito que e essa a consulta usada.
     */
    @Test
    void desativadoNaoEConcedido() {
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of());

        assertThat(service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título")).isZero();
        verify(concedidoRepository, never()).save(any(BeneficioConcedido.class));
    }

    /** Sem turma ativa nao ha professor, e sem professor nao ha beneficio (ADR-006 §5). */
    @Test
    void alunoSemTurmaNaoRecebeNada() {
        when(turmaFacade.professorDoAluno(alunoId)).thenReturn(Optional.empty());

        assertThat(service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título")).isZero();
        verify(beneficioRepository, never()).findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(any(), any());
    }

    // --- aviso no sino (RF82) ------------------------------------------------

    /** O criterio de teste da issue: dois beneficios ativos, dois eventos (dois avisos). */
    @Test
    void cadaConcessaoPublicaOSeuEvento() {
        Beneficio ponto = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto.");
        Beneficio orientacao = new Beneficio(professorId, faseId, "Orientação", "Trinta minutos.");
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of(ponto, orientacao));

        service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título");

        ArgumentCaptor<BeneficioConcedidoEvent> captor = ArgumentCaptor.forClass(BeneficioConcedidoEvent.class);
        verify(eventPublisher, times(2)).publishEvent(captor.capture());
        assertThat(captor.getAllValues()).extracting(BeneficioConcedidoEvent::beneficioTitulo)
                .containsExactly("Ponto extra", "Orientação");
        assertThat(captor.getAllValues()).extracting(BeneficioConcedidoEvent::alunoId).containsOnly(alunoId);
        assertThat(captor.getAllValues()).extracting(BeneficioConcedidoEvent::faseNome)
                .containsOnly("Aprendiz de Título");
    }

    @Test
    void beneficioQueOAlunoJaTemNaoPublicaDeNovo() {
        Beneficio ponto = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto.");
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of(ponto));
        when(concedidoRepository.existsByBeneficioIdAndAlunoId(ponto.getId(), alunoId)).thenReturn(true);

        service.concederPelaFase(jornadaId, faseId, "Aprendiz de Título");

        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }
}
