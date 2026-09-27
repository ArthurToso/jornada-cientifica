package br.ufpr.jornadacientifica.turma.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.api.AlunoSemTurmaDTO;
import br.ufpr.jornadacientifica.turma.api.MatriculaDTO;
import br.ufpr.jornadacientifica.turma.api.evento.MatriculaRealizadaEvent;
import br.ufpr.jornadacientifica.turma.dominio.EstadoMatricula;
import br.ufpr.jornadacientifica.turma.dominio.Matricula;
import br.ufpr.jornadacientifica.turma.dominio.Turma;
import br.ufpr.jornadacientifica.turma.infra.MatriculaRepository;
import br.ufpr.jornadacientifica.turma.infra.TurmaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Regra 6: quem pode matricular quem, e o que sobra no banco ao desmatricular. */
class MatriculaServiceTest {

    private final MatriculaRepository matriculaRepository = mock(MatriculaRepository.class);
    private final TurmaRepository turmaRepository = mock(TurmaRepository.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final TurmaService turmaService =
            new TurmaService(turmaRepository, matriculaRepository, identidadeFacade);
    private final MatriculaService matriculaService =
            new MatriculaService(matriculaRepository, turmaRepository, turmaService, identidadeFacade, eventPublisher);

    private final UUID professorId = UUID.randomUUID();
    private final UUID outroProfessorId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    private Turma turma;

    @BeforeEach
    void configurarCenario() {
        turma = new Turma("Metodologia Cientifica", "TADS-MC-2026-1", "2026/1", professorId);
        when(turmaRepository.findById(turma.getId())).thenReturn(Optional.of(turma));
        when(identidadeFacade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Aluno Um", "aluno1@ufpr.br", "ALUNO")));
    }

    @Test
    void deveMatricularAlunoNaTurmaDoProprioProfessor() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.empty());

        MatriculaDTO matricula = matriculaService.matricular(turma.getId(), professorId, alunoId);

        assertThat(matricula.estado()).isEqualTo("ATIVA");
        assertThat(matricula.alunoId()).isEqualTo(alunoId);
        assertThat(matricula.turmaId()).isEqualTo(turma.getId());
    }

    /** Ter o papel PROFESSOR nao basta: tem que ser o dono da turma. */
    @Test
    void naoDeveMatricularEmTurmaDeOutroProfessor() {
        assertThatThrownBy(() -> matriculaService.matricular(turma.getId(), outroProfessorId, alunoId))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);

        verify(matriculaRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void naoDeveMatricularQuemNaoEAluno() {
        UUID professorAlvo = UUID.randomUUID();
        when(identidadeFacade.obterUsuario(professorAlvo)).thenReturn(Optional.of(
                new UsuarioDTO(professorAlvo, "Outro Professor", "outro.prof@ufpr.br", "PROFESSOR")));

        assertThatThrownBy(() -> matriculaService.matricular(turma.getId(), professorId, professorAlvo))
                .isInstanceOf(MatriculaInvalidaException.class)
                .hasMessageContaining("ALUNO");
    }

    @Test
    void naoDeveMatricularAlunoQueNaoExiste() {
        UUID ninguem = UUID.randomUUID();
        when(identidadeFacade.obterUsuario(ninguem)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matriculaService.matricular(turma.getId(), professorId, ninguem))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    /**
     * Dois professores clicam em Matricular no mesmo aluno ao mesmo tempo: os dois
     * passam pela checagem previa, e so o indice unico parcial da V14 barra o segundo.
     * O erro do banco tem de virar 409, e nao 500.
     */
    @Test
    void corridaEntreDoisProfessoresViraConflitoEmVezDeErroInterno() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.empty());
        when(matriculaRepository.saveAndFlush(any(Matricula.class)))
                .thenThrow(new DataIntegrityViolationException("uk_trm_matricula_aluno_ativa"));

        assertThatThrownBy(() -> matriculaService.matricular(turma.getId(), professorId, alunoId))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasMessageContaining("outra turma");
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    // --- aviso de matricula (RF81) -----------------------------------------

    @Test
    void matricularPublicaOEventoComATurmaEOAluno() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.empty());

        MatriculaDTO matricula = matriculaService.matricular(turma.getId(), professorId, alunoId);

        ArgumentCaptor<MatriculaRealizadaEvent> captor = ArgumentCaptor.forClass(MatriculaRealizadaEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        MatriculaRealizadaEvent evento = captor.getValue();
        assertThat(evento.alunoId()).isEqualTo(alunoId);
        assertThat(evento.matriculaId()).isEqualTo(matricula.id());
        assertThat(evento.turmaCodigo()).isEqualTo("TADS-MC-2026-1");
        assertThat(evento.eventoId()).isNotNull();
    }

    /**
     * Rematricular na mesma turma reaproveita a linha, entao o matriculaId se repete.
     * O eventoId nao: e ele que faz a rematricula gerar um aviso novo.
     */
    @Test
    void rematricularPublicaOutroEventoParaAMesmaMatricula() {
        Matricula antiga = new Matricula(turma.getId(), alunoId);
        antiga.desativar();
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.of(antiga));

        matriculaService.matricular(turma.getId(), professorId, alunoId);
        antiga.desativar();
        matriculaService.matricular(turma.getId(), professorId, alunoId);

        ArgumentCaptor<MatriculaRealizadaEvent> captor = ArgumentCaptor.forClass(MatriculaRealizadaEvent.class);
        verify(eventPublisher, times(2)).publishEvent(captor.capture());
        MatriculaRealizadaEvent primeiro = captor.getAllValues().get(0);
        MatriculaRealizadaEvent segundo = captor.getAllValues().get(1);
        assertThat(segundo.matriculaId()).isEqualTo(primeiro.matriculaId());
        assertThat(segundo.eventoId()).isNotEqualTo(primeiro.eventoId());
    }

    // --- alunos sem turma (RF75) -------------------------------------------

    @Test
    void alunoRecemCadastradoApareceNaListaDeSemTurma() {
        UsuarioDTO novo = new UsuarioDTO(alunoId, "Aluno Um", "aluno1@ufpr.br", "ALUNO");
        when(identidadeFacade.listarAlunos()).thenReturn(List.of(novo));
        when(matriculaRepository.findByEstado(EstadoMatricula.ATIVA)).thenReturn(List.of());

        List<AlunoSemTurmaDTO> semTurma = matriculaService.listarAlunosSemTurma();

        assertThat(semTurma).containsExactly(new AlunoSemTurmaDTO(alunoId, "Aluno Um", "aluno1@ufpr.br"));
    }

    @Test
    void alunoComMatriculaAtivaNaoApareceNaListaDeSemTurma() {
        UUID matriculadoId = UUID.randomUUID();
        when(identidadeFacade.listarAlunos()).thenReturn(List.of(
                new UsuarioDTO(alunoId, "Aluno Um", "aluno1@ufpr.br", "ALUNO"),
                new UsuarioDTO(matriculadoId, "Aluno Dois", "aluno2@ufpr.br", "ALUNO")));
        when(matriculaRepository.findByEstado(EstadoMatricula.ATIVA))
                .thenReturn(List.of(new Matricula(turma.getId(), matriculadoId)));

        List<AlunoSemTurmaDTO> semTurma = matriculaService.listarAlunosSemTurma();

        assertThat(semTurma).extracting(AlunoSemTurmaDTO::alunoId).containsExactly(alunoId);
    }

    /**
     * Desmatriculado = so matriculas INATIVA. Ele volta a estar sem turma. A consulta
     * so pede as ATIVA ao repositorio, entao a linha INATIVA nem chega aqui.
     */
    @Test
    void alunoDesmatriculadoVoltaAAparecerNaListaDeSemTurma() {
        when(identidadeFacade.listarAlunos()).thenReturn(List.of(
                new UsuarioDTO(alunoId, "Aluno Um", "aluno1@ufpr.br", "ALUNO")));
        when(matriculaRepository.findByEstado(EstadoMatricula.ATIVA)).thenReturn(List.of());

        List<AlunoSemTurmaDTO> semTurma = matriculaService.listarAlunosSemTurma();

        assertThat(semTurma).extracting(AlunoSemTurmaDTO::alunoId).containsExactly(alunoId);
        verify(matriculaRepository).findByEstado(EstadoMatricula.ATIVA);
    }

    /**
     * Um aluno, uma turma ativa. O indice unico parcial da V14 e a ultima linha de
     * defesa; aqui o servico recusa antes, dizendo em qual turma ele esta.
     */
    @Test
    void naoDeveMatricularAlunoQueJaEstaAtivoEmOutraTurma() {
        Turma outraTurma = new Turma("Outra", "TADS-OUTRA-2026-1", "2026/1", outroProfessorId);
        when(turmaRepository.findById(outraTurma.getId())).thenReturn(Optional.of(outraTurma));
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.of(new Matricula(outraTurma.getId(), alunoId)));

        assertThatThrownBy(() -> matriculaService.matricular(turma.getId(), professorId, alunoId))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasMessageContaining("TADS-OUTRA-2026-1");
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    /**
     * Rematricular reaproveita a linha antiga em vez de criar outra: duas linhas do
     * mesmo par (turma, aluno) tornariam o historico ambiguo.
     */
    @Test
    void deveReativarMatriculaAntigaEmVezDeCriarOutraLinha() {
        Matricula antiga = new Matricula(turma.getId(), alunoId);
        antiga.desativar();
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.of(antiga));

        MatriculaDTO matricula = matriculaService.matricular(turma.getId(), professorId, alunoId);

        assertThat(matricula.id()).isEqualTo(antiga.getId());
        assertThat(matricula.estado()).isEqualTo("ATIVA");
        verify(matriculaRepository).saveAndFlush(antiga);
    }

    /** Desmatricular nao apaga: a linha continua, com estado INATIVA. */
    @Test
    void desmatricularDeixaALinhaNoBancoComoInativa() {
        Matricula ativa = new Matricula(turma.getId(), alunoId);
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.of(ativa));

        MatriculaDTO matricula = matriculaService.desmatricular(turma.getId(), professorId, alunoId);

        assertThat(matricula.estado()).isEqualTo("INATIVA");
        assertThat(ativa.getEstado()).isEqualTo(EstadoMatricula.INATIVA);
        verify(matriculaRepository, never()).delete(org.mockito.ArgumentMatchers.any());
        verify(matriculaRepository, never()).deleteById(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void naoDeveDesmatricularAlunoQueNaoEstaNaTurma() {
        when(matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), alunoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matriculaService.desmatricular(turma.getId(), professorId, alunoId))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void professorEnsinaAlunoDaPropriaTurma() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.of(new Matricula(turma.getId(), alunoId)));

        assertThat(matriculaService.professorEnsinaAluno(professorId, alunoId)).isTrue();
        assertThat(matriculaService.professorEnsinaAluno(outroProfessorId, alunoId)).isFalse();
    }

    /** Aluno desmatriculado deixa de ser aluno de qualquer professor. */
    @Test
    void professorNaoEnsinaAlunoSemMatriculaAtiva() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());

        assertThat(matriculaService.professorEnsinaAluno(professorId, alunoId)).isFalse();
        assertThat(matriculaService.alunoTemTurmaAtiva(alunoId)).isFalse();
    }

    @Test
    void deveListarSoOsAlunosAtivosDasTurmasDoProfessor() {
        UUID outroAlunoId = UUID.randomUUID();
        when(turmaRepository.findByProfessorIdOrderByCriadaEmDesc(professorId)).thenReturn(List.of(turma));
        when(matriculaRepository.findByTurmaIdInAndEstado(List.of(turma.getId()), EstadoMatricula.ATIVA))
                .thenReturn(List.of(new Matricula(turma.getId(), alunoId), new Matricula(turma.getId(), outroAlunoId)));

        List<UUID> alunos = matriculaService.listarAlunosDoProfessor(professorId);

        assertThat(alunos).containsExactlyInAnyOrder(alunoId, outroAlunoId);
    }

    /** RF80: a quem avisar de uma entrega e o dono da turma em que o aluno esta ativo. */
    @Test
    void professorDoAlunoEODonoDaTurmaAtiva() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.of(new Matricula(turma.getId(), alunoId)));

        assertThat(matriculaService.professorDoAluno(alunoId)).contains(professorId);
    }

    /**
     * Sem matricula ATIVA — nunca matriculado ou desmatriculado (a linha fica INATIVA) —
     * nao ha professor: a consulta so olha a matricula ativa.
     */
    @Test
    void alunoSemMatriculaAtivaNaoTemProfessor() {
        when(matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA))
                .thenReturn(Optional.empty());

        assertThat(matriculaService.professorDoAluno(alunoId)).isEmpty();
    }

    @Test
    void professorSemTurmaNaoTemAluno() {
        when(turmaRepository.findByProfessorIdOrderByCriadaEmDesc(outroProfessorId)).thenReturn(List.of());

        assertThat(matriculaService.listarAlunosDoProfessor(outroProfessorId)).isEmpty();
    }
}
