package br.ufpr.jornadacientifica.turma.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.api.AlunoNaTurmaDTO;
import br.ufpr.jornadacientifica.turma.api.DetalheTurmaDTO;
import br.ufpr.jornadacientifica.turma.api.TurmaDTO;
import br.ufpr.jornadacientifica.turma.api.TurmaDoAlunoDTO;
import br.ufpr.jornadacientifica.turma.dominio.EstadoMatricula;
import br.ufpr.jornadacientifica.turma.dominio.Matricula;
import br.ufpr.jornadacientifica.turma.dominio.Turma;
import br.ufpr.jornadacientifica.turma.infra.MatriculaRepository;
import br.ufpr.jornadacientifica.turma.infra.TurmaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Criacao e leitura de turmas.
 *
 * Este modulo depende SO de {@code identidade}, e de mais nenhum outro. E o que
 * mantem o grafo de beans sem ciclo quando {@code submissao}, {@code arquivo} e
 * {@code jornada} passam a chamar a TurmaFacade — ver ADR-006.
 */
@Service
public class TurmaService {

    private static final String PROFESSOR_DESCONHECIDO = "(professor nao encontrado)";
    private static final String ALUNO_DESCONHECIDO = "(aluno nao encontrado)";

    private final TurmaRepository turmaRepository;
    private final MatriculaRepository matriculaRepository;
    private final IdentidadeFacade identidadeFacade;

    public TurmaService(
            TurmaRepository turmaRepository,
            MatriculaRepository matriculaRepository,
            IdentidadeFacade identidadeFacade) {
        this.turmaRepository = turmaRepository;
        this.matriculaRepository = matriculaRepository;
        this.identidadeFacade = identidadeFacade;
    }

    /**
     * O codigo e unico no sistema inteiro, e nao por professor: ele e o que o aluno
     * ve e o que a secretaria usa para falar da turma. A checagem aqui existe para o
     * professor receber "ja existe" em vez do erro cru da constraint do banco.
     */
    @Transactional
    public TurmaDTO criar(UUID professorId, String nome, String codigo, String periodo) {
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (turmaRepository.existsByCodigo(codigoNormalizado)) {
            throw new ConflitoDeEstadoException("Ja existe uma turma com o codigo " + codigoNormalizado + ".");
        }
        Turma turma = new Turma(nome.trim(), codigoNormalizado, periodo.trim(), professorId);
        turmaRepository.save(turma);
        return new TurmaDTO(turma.getId(), turma.getNome(), turma.getCodigo(), turma.getPeriodo(), 0, turma.getCriadaEm());
    }

    @Transactional(readOnly = true)
    public List<TurmaDTO> listarDoProfessor(UUID professorId) {
        List<Turma> turmas = turmaRepository.findByProfessorIdOrderByCriadaEmDesc(professorId);

        List<TurmaDTO> resposta = new ArrayList<>();
        for (Turma turma : turmas) {
            int quantosAlunos = matriculaRepository
                    .findByTurmaIdAndEstado(turma.getId(), EstadoMatricula.ATIVA)
                    .size();
            resposta.add(new TurmaDTO(
                    turma.getId(),
                    turma.getNome(),
                    turma.getCodigo(),
                    turma.getPeriodo(),
                    quantosAlunos,
                    turma.getCriadaEm()));
        }
        return resposta;
    }

    /** Detalhe com a lista de alunos ativos. So o professor dono enxerga. RF87. */
    @Transactional(readOnly = true)
    public DetalheTurmaDTO obterDetalhe(UUID turmaId, UUID professorId) {
        Turma turma = carregarTurmaDoProfessor(turmaId, professorId);

        List<Matricula> ativas = matriculaRepository.findByTurmaIdAndEstado(turmaId, EstadoMatricula.ATIVA);
        List<AlunoNaTurmaDTO> alunos = new ArrayList<>();
        for (Matricula matricula : ativas) {
            alunos.add(montarAluno(matricula));
        }

        return new DetalheTurmaDTO(
                turma.getId(),
                turma.getNome(),
                turma.getCodigo(),
                turma.getPeriodo(),
                turma.getCriadaEm(),
                alunos);
    }

    /**
     * As turmas em que o aluno esta MATRICULADO HOJE. Como ele pode ter no maximo uma
     * matricula ativa, a lista tem zero ou um item — continua sendo lista porque e o
     * que a tela consome e porque a regra de "uma turma so" e de negocio, nao de
     * formato de resposta.
     */
    @Transactional(readOnly = true)
    public List<TurmaDoAlunoDTO> listarDoAluno(UUID alunoId) {
        Optional<Matricula> ativa = matriculaRepository.findByAlunoIdAndEstado(alunoId, EstadoMatricula.ATIVA);
        if (ativa.isEmpty()) {
            return List.of();
        }

        Matricula matricula = ativa.get();
        Optional<Turma> turma = turmaRepository.findById(matricula.getTurmaId());
        if (turma.isEmpty()) {
            return List.of();
        }

        return List.of(montarTurmaDoAluno(turma.get(), matricula));
    }

    /**
     * Carrega a turma exigindo que ela seja deste professor. Regra 6: nao basta ter o
     * papel PROFESSOR, tem que ser o dono — senao um professor gerenciaria a turma de
     * outro so trocando o UUID da URL.
     */
    public Turma carregarTurmaDoProfessor(UUID turmaId, UUID professorId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma nao encontrada."));
        if (!turma.pertenceAo(professorId)) {
            throw new AccessDeniedException("Esta turma nao e sua.");
        }
        return turma;
    }

    private AlunoNaTurmaDTO montarAluno(Matricula matricula) {
        Optional<UsuarioDTO> aluno = identidadeFacade.obterUsuario(matricula.getAlunoId());
        if (aluno.isEmpty()) {
            return new AlunoNaTurmaDTO(matricula.getAlunoId(), ALUNO_DESCONHECIDO, "", matricula.getMatriculadoEm());
        }
        return new AlunoNaTurmaDTO(
                matricula.getAlunoId(),
                aluno.get().nomeCompleto(),
                aluno.get().emailInstitucional(),
                matricula.getMatriculadoEm());
    }

    private TurmaDoAlunoDTO montarTurmaDoAluno(Turma turma, Matricula matricula) {
        Optional<UsuarioDTO> professor = identidadeFacade.obterUsuario(turma.getProfessorId());
        String nomeDoProfessor = PROFESSOR_DESCONHECIDO;
        if (professor.isPresent()) {
            nomeDoProfessor = professor.get().nomeCompleto();
        }
        return new TurmaDoAlunoDTO(
                turma.getId(),
                turma.getNome(),
                turma.getCodigo(),
                turma.getPeriodo(),
                nomeDoProfessor,
                matricula.getMatriculadoEm());
    }
}
