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
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
    private final ApplicationEventPublisher eventPublisher;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            TurmaRepository turmaRepository,
            TurmaService turmaService,
            IdentidadeFacade identidadeFacade,
            ApplicationEventPublisher eventPublisher) {
        this.matriculaRepository = matriculaRepository;
        this.turmaRepository = turmaRepository;
        this.turmaService = turmaService;
        this.identidadeFacade = identidadeFacade;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Matricula um aluno escolhido na lista de alunos sem turma. RF87, RF75, RF81.
     *
     * Se o aluno ja esteve nesta turma e saiu, a linha antiga e REATIVADA em vez de
     * uma nova ser criada. Duas linhas do mesmo par (turma, aluno) tornariam o
     * historico ambiguo, e a linha de antes ja guarda a data em que ele entrou pela
     * primeira vez.
     *
     * O MatriculaRealizadaEvent sai nos dois caminhos, depois de gravar. Publicar aqui
     * nao entrega nada ainda: quem escuta usa @TransactionalEventListener e so roda
     * depois do commit desta transacao. Se a gravacao virar 409, nao ha commit, e o
     * aluno nao e avisado.
     */
    @Transactional
    public MatriculaDTO matricular(UUID turmaId, UUID professorId, UUID alunoId) {
        Turma turma = turmaService.carregarTurmaDoProfessor(turmaId, professorId);
        UsuarioDTO aluno = resolverAluno(alunoId);

        exigirQueNaoEstejaAtivoEmOutraTurma(aluno.id(), turma.getId());

        Matricula matricula;
        Optional<Matricula> jaExistente = matriculaRepository.findByTurmaIdAndAlunoId(turma.getId(), aluno.id());
        if (jaExistente.isPresent()) {
            matricula = jaExistente.get();
            matricula.reativar();
        } else {
            matricula = new Matricula(turma.getId(), aluno.id());
        }

        gravarRecusandoSegundaMatriculaAtiva(matricula);
        eventPublisher.publishEvent(new MatriculaRealizadaEvent(
                UUID.randomUUID(), matricula.getId(), aluno.id(), turma.getCodigo(), turma.getNome()));
        return montar(matricula, aluno);
    }

    /**
     * Alunos cadastrados sem matricula ATIVA em turma nenhuma. RF75.
     *
     * Quem so tem matriculas INATIVA (foi desmatriculado) tambem esta sem turma e entra
     * na lista. Nenhum professor "possui" esses alunos, entao qualquer professor os ve
     * — e e isso que permite matricula-los.
     *
     * O cruzamento e feito aqui, em memoria, e nao com JOIN entre idt_usuario e
     * trm_matricula: as duas tabelas sao de modulos diferentes (CLAUDE.md secao 5).
     * Na escala do projeto (RNF: 100 usuarios) sao duas consultas pequenas.
     */
    @Transactional(readOnly = true)
    public List<AlunoSemTurmaDTO> listarAlunosSemTurma() {
        Set<UUID> comTurmaAtiva = new HashSet<>();
        for (Matricula ativa : matriculaRepository.findByEstado(EstadoMatricula.ATIVA)) {
            comTurmaAtiva.add(ativa.getAlunoId());
        }

        List<AlunoSemTurmaDTO> semTurma = new ArrayList<>();
        for (UsuarioDTO aluno : identidadeFacade.listarAlunos()) {
            if (!comTurmaAtiva.contains(aluno.id())) {
                semTurma.add(new AlunoSemTurmaDTO(aluno.id(), aluno.nomeCompleto(), aluno.emailInstitucional()));
            }
        }
        return semTurma;
    }

    /**
     * Desmatricula: a linha continua, o estado vira INATIVA. RF87.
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

    private UsuarioDTO resolverAluno(UUID alunoId) {
        UsuarioDTO usuario = identidadeFacade.obterUsuario(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno nao encontrado."));

        if (!PAPEL_ALUNO.equals(usuario.papel())) {
            throw new MatriculaInvalidaException("So e possivel matricular usuarios com o papel ALUNO.");
        }
        return usuario;
    }

    /**
     * Rede de seguranca para dois professores matriculando o mesmo aluno ao mesmo
     * tempo. As duas requisicoes passam por exigirQueNaoEstejaAtivoEmOutraTurma (uma
     * ainda nao enxerga a matricula da outra), e so o indice unico parcial da V14
     * separa as duas. Sem este tratamento, a perdedora receberia 500 em vez de 409.
     *
     * saveAndFlush, e nao save: o SQL precisa ir ao banco agora, para que a violacao
     * estoure dentro deste try. Com save() — ou so com o dirty checking, no caso da
     * reativacao — o Hibernate adiaria o SQL ate o commit, ja fora daqui, e o catch
     * nunca rodaria. Mesmo padrao de CadastroService.salvarRecusandoEmailDuplicado.
     */
    private void gravarRecusandoSegundaMatriculaAtiva(Matricula matricula) {
        try {
            matriculaRepository.saveAndFlush(matricula);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoDeEstadoException(
                    "Este aluno acabou de ser matriculado em outra turma. A lista foi atualizada.");
        }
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
