package br.ufpr.jornadacientifica.turma.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.api.MatriculaDTO;
import br.ufpr.jornadacientifica.turma.dominio.EstadoMatricula;
import br.ufpr.jornadacientifica.turma.dominio.Matricula;
import br.ufpr.jornadacientifica.turma.dominio.Turma;
import br.ufpr.jornadacientifica.turma.infra.MatriculaRepository;
import br.ufpr.jornadacientifica.turma.infra.TurmaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Matricula e desmatricula de alunos, e as consultas de vinculo que a TurmaFacade
 * expoe para os outros modulos.
 */
@Service
public class MatriculaService {

    private static final String PAPEL_ALUNO = "ALUNO";
    private static final String ALUNO_DESCONHECIDO = "(aluno nao encontrado)";

    private final MatriculaRepository matriculaRepository;
    private final TurmaRepository turmaRepository;
    private final TurmaService turmaService;
    private final IdentidadeFacade identidadeFacade;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            TurmaRepository turmaRepository,
            TurmaService turmaService,
            IdentidadeFacade identidadeFacade) {
        this.matriculaRepository = matriculaRepository;
        this.turmaRepository = turmaRepository;
        this.turmaService = turmaService;
        this.identidadeFacade = identidadeFacade;
    }

    /**
     * Matricula um aluno pelo e-mail institucional. RF03.
     *
     * Pelo e-mail, e nao pelo UUID: e o que o professor tem na mao. Quem traduz
     * e-mail para id e a IdentidadeFacade — este modulo nao alcanca o repository de
     * identidade.
     *
     * Se o aluno ja esteve nesta turma e saiu, a linha antiga e REATIVADA em vez de
     * uma nova ser criada. Duas linhas do mesmo par (turma, aluno) tornariam o
     * historico ambiguo, e a linha de antes ja guarda a data em que ele entrou pela
     * primeira vez.
     */
    @Transactional
    public MatriculaDTO matricular(UUID turmaId, UUID professorId, String emailDoAluno) {
        Turma turma = turmaService.carregarTurmaDoProfessor(turmaId, professorId);
        UsuarioDTO aluno = resolverAluno(emailDoAluno);

        exigirQueNaoEstejaAtivoEmOutraTurma(aluno.id(), turma.getId());

        Optional<Matricula> jaExistente = matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), aluno.id());
        if (jaExistente.isPresent()) {
            Matricula reaproveitada = jaExistente.get();
            reaproveitada.reativar();
            return montar(reaproveitada, aluno);
        }

        Matricula matricula = new Matricula(turma.getId(), aluno.id());
        matriculaRepository.save(matricula);
        return montar(matricula, aluno);
    }

    /**
     * Desmatricula: a linha continua, o estado vira INATIVA. RF03.
     *
     * O que o aluno ja produziu e os pareceres que ele ja recebeu nao sao tocados —
     * sao historico permanente (regra 2). O que ele perde e o acesso: sem matricula
     * ativa ele nao tem jornada, e o professor deixa de ve-lo na fila de avaliacao.
     */
    @Transactional
    public MatriculaDTO desmatricular(UUID turmaId, UUID professorId, UUID alunoId) {
        turmaService.carregarTurmaDoProfessor(turmaId, professorId);

        Matricula matricula = matriculaRepository.findByTurmaIdAndAlunoId(turmaId, alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Este aluno nao esta nesta turma."));

        if (!matricula.estaAtiva()) {
            throw new ConflitoDeEstadoException("Este aluno ja foi desmatriculado desta turma.");
        }

        matricula.desativar();
        return montar(matricula, identidadeFacade.obterUsuario(alunoId).orElse(null));
    }

    /** Regra 6, na forma que a TurmaFacade expoe. */
    @Transactional(readOnly = true)
    public boolean professorEnsinaAluno(UUID professorId, UUID alunoId) {
        Optional<Matricula> ativa = matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA);
        if (ativa.isEmpty()) {
            return false;
        }
        Optional<Turma> turma = turmaRepository.findById(ativa.get().getTurmaId());
        if (turma.isEmpty()) {
            return false;
        }
        return turma.get().pertenceAo(professorId);
    }

    /** Ids dos alunos com matricula ativa em alguma turma deste professor. */
    @Transactional(readOnly = true)
    public List<UUID> listarAlunosDoProfessor(UUID professorId) {
        List<Turma> turmas = turmaRepository.findByProfessorIdOrderByCriadaEmDesc(professorId);
        if (turmas.isEmpty()) {
            return List.of();
        }

        List<UUID> turmaIds = new ArrayList<>();
        for (Turma turma : turmas) {
            turmaIds.add(turma.getId());
        }

        List<Matricula> ativas = matriculaRepository.findByTurmaIdInAndEstado(turmaIds, EstadoMatricula.ATIVA);
        List<UUID> alunoIds = new ArrayList<>();
        for (Matricula matricula : ativas) {
            alunoIds.add(matricula.getAlunoId());
        }
        return alunoIds;
    }

    /**
     * Quem avalia este aluno hoje: o professor dono da turma em que ele tem matricula
     * ATIVA. Vazio sem matricula ativa. Como o aluno tem no maximo uma turma ativa
     * (ADR-006 secao 4), a resposta e um professor so, nunca uma lista.
     */
    @Transactional(readOnly = true)
    public Optional<UUID> professorDoAluno(UUID alunoId) {
        Optional<Matricula> ativa = matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA);
        if (ativa.isEmpty()) {
            return Optional.empty();
        }
        Optional<Turma> turma = turmaRepository.findById(ativa.get().getTurmaId());
        if (turma.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(turma.get().getProfessorId());
    }

    @Transactional(readOnly = true)
    public boolean alunoTemTurmaAtiva(UUID alunoId) {
        return matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA).isPresent();
    }

    private UsuarioDTO resolverAluno(String emailDoAluno) {
        String email = emailDoAluno.trim().toLowerCase();
        UsuarioDTO usuario = identidadeFacade.obterUsuarioPorEmail(email)
                .orElseThrow(() -> new MatriculaInvalidaException(
                        "Nao existe usuario com o e-mail " + email + "."));

        if (!PAPEL_ALUNO.equals(usuario.papel())) {
            throw new MatriculaInvalidaException("So e possivel matricular usuarios com o papel ALUNO.");
        }
        return usuario;
    }

    /**
     * O indice unico parcial da V14 ja impediria duas matriculas ativas do mesmo
     * aluno, mas explodiria so no flush, com a mensagem crua do banco. Perguntar
     * antes troca isso por um 409 que diz em que turma ele esta.
     */
    private void exigirQueNaoEstejaAtivoEmOutraTurma(UUID alunoId, UUID turmaId) {
        Optional<Matricula> ativa = matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA);
        if (ativa.isEmpty()) {
            return;
        }
        if (ativa.get().getTurmaId().equals(turmaId)) {
            throw new ConflitoDeEstadoException("Este aluno ja esta matriculado nesta turma.");
        }

        Optional<Turma> outraTurma = turmaRepository.findById(ativa.get().getTurmaId());
        String onde = "em outra turma";
        if (outraTurma.isPresent()) {
            onde = "na turma " + outraTurma.get().getCodigo();
        }
        throw new ConflitoDeEstadoException(
                "Este aluno ja esta matriculado " + onde + ". Desmatricule-o de la primeiro.");
    }

    private MatriculaDTO montar(Matricula matricula, UsuarioDTO aluno) {
        String nome = ALUNO_DESCONHECIDO;
        String email = "";
        if (aluno != null) {
            nome = aluno.nomeCompleto();
            email = aluno.emailInstitucional();
        }
        return new MatriculaDTO(
                matricula.getId(),
                matricula.getTurmaId(),
                matricula.getAlunoId(),
                nome,
                email,
                matricula.getEstado().name(),
                matricula.getMatriculadoEm());
    }
}
