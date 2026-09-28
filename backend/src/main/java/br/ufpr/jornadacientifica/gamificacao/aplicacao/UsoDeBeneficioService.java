package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.ConcessaoDoBeneficioDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.AcaoDeUso;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.dominio.RegistroDeUso;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.RegistroDeUsoRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * O professor registra que o aluno ja usou o beneficio, e desfaz uma marcacao errada
 * (RF78). Cada acao muda o estado em BeneficioConcedido e acrescenta um RegistroDeUso,
 * que nunca e apagado.
 *
 * Duas conferencias, as duas com 403 (regra 6):
 * 1. o beneficio e do professor que chamou;
 * 2. o professor AINDA ensina o aluno (TurmaFacade.professorEnsinaAluno). O aluno que
 *    trocou de turma continua com o beneficio, mas quem aplica agora e o professor dele.
 */
@Service
public class UsoDeBeneficioService {

    private static final String ALUNO_DESCONHECIDO = "(aluno nao encontrado)";

    private final BeneficioRepository beneficioRepository;
    private final BeneficioConcedidoRepository concedidoRepository;
    private final RegistroDeUsoRepository registroDeUsoRepository;
    private final TurmaFacade turmaFacade;
    private final IdentidadeFacade identidadeFacade;

    public UsoDeBeneficioService(
            BeneficioRepository beneficioRepository,
            BeneficioConcedidoRepository concedidoRepository,
            RegistroDeUsoRepository registroDeUsoRepository,
            TurmaFacade turmaFacade,
            IdentidadeFacade identidadeFacade) {
        this.beneficioRepository = beneficioRepository;
        this.concedidoRepository = concedidoRepository;
        this.registroDeUsoRepository = registroDeUsoRepository;
        this.turmaFacade = turmaFacade;
        this.identidadeFacade = identidadeFacade;
    }

    /** Quem recebeu o beneficio e o estado de cada um. So o dono do beneficio ve. */
    @Transactional(readOnly = true)
    public List<ConcessaoDoBeneficioDTO> listarConcessoes(UUID beneficioId, UUID professorId) {
        carregarDoProfessor(beneficioId, professorId);
        List<ConcessaoDoBeneficioDTO> resultado = new ArrayList<>();
        for (BeneficioConcedido concedido : concedidoRepository.findByBeneficioIdOrderByConcedidoEmAsc(beneficioId)) {
            resultado.add(montar(concedido, professorId));
        }
        return resultado;
    }

    @Transactional
    public ConcessaoDoBeneficioDTO marcarComoUtilizado(UUID beneficioId, UUID concessaoId, UUID professorId) {
        BeneficioConcedido concedido = carregarConcessao(beneficioId, concessaoId, professorId);
        if (concedido.estaUtilizado()) {
            throw new ConflitoDeEstadoException("Este beneficio ja esta marcado como utilizado.");
        }
        concedido.marcarComoUtilizado(professorId);
        registroDeUsoRepository.save(new RegistroDeUso(concedido.getId(), AcaoDeUso.MARCADO, professorId));
        return montar(concedido, professorId);
    }

    /**
     * Desfaz uma marcacao errada. O estado volta a "disponivel", mas a marcacao desfeita
     * continua no historico, e o desfazer entra nele tambem.
     */
    @Transactional
    public ConcessaoDoBeneficioDTO desfazerUso(UUID beneficioId, UUID concessaoId, UUID professorId) {
        BeneficioConcedido concedido = carregarConcessao(beneficioId, concessaoId, professorId);
        if (!concedido.estaUtilizado()) {
            throw new ConflitoDeEstadoException("Este beneficio nao esta marcado como utilizado.");
        }
        concedido.desfazerUso();
        registroDeUsoRepository.save(new RegistroDeUso(concedido.getId(), AcaoDeUso.DESFEITO, professorId));
        return montar(concedido, professorId);
    }

    /**
     * As duas conferencias de marcar e desfazer: o beneficio e do professor, a concessao
     * e daquele beneficio, e o professor ainda ensina o aluno.
     */
    private BeneficioConcedido carregarConcessao(UUID beneficioId, UUID concessaoId, UUID professorId) {
        carregarDoProfessor(beneficioId, professorId);
        BeneficioConcedido concedido = concedidoRepository.findById(concessaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Concessao nao encontrada."));
        if (!concedido.getBeneficioId().equals(beneficioId)) {
            throw new RecursoNaoEncontradoException("Concessao nao encontrada neste beneficio.");
        }
        if (!turmaFacade.professorEnsinaAluno(professorId, concedido.getAlunoId())) {
            throw new AccessDeniedException("Este aluno nao esta mais em uma turma sua.");
        }
        return concedido;
    }

    private Beneficio carregarDoProfessor(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = beneficioRepository.findById(beneficioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Beneficio nao encontrado."));
        if (!beneficio.pertenceAo(professorId)) {
            throw new AccessDeniedException("Este beneficio e de outro professor.");
        }
        return beneficio;
    }

    private ConcessaoDoBeneficioDTO montar(BeneficioConcedido concedido, UUID professorId) {
        String nome = ALUNO_DESCONHECIDO;
        String email = "";
        Optional<UsuarioDTO> aluno = identidadeFacade.obterUsuario(concedido.getAlunoId());
        if (aluno.isPresent()) {
            nome = aluno.get().nomeCompleto();
            email = aluno.get().emailInstitucional();
        }
        return new ConcessaoDoBeneficioDTO(
                concedido.getId(),
                concedido.getAlunoId(),
                nome,
                email,
                concedido.getConcedidoEm(),
                concedido.getUtilizadoEm(),
                turmaFacade.professorEnsinaAluno(professorId, concedido.getAlunoId()));
    }
}
