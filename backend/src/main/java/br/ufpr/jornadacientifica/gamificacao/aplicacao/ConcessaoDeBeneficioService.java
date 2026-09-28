package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.BeneficioConcedidoEvent;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Concede ao aluno os beneficios do professor dele quando ele conclui uma fase pela
 * PRIMEIRA vez (RF77, ADR-009).
 *
 * "Primeira vez" nao e decidido aqui: quem chama (OuvinteDeFaseConcluida) so chama este
 * servico quando o credito de XP da fase entrou agora — o livro-razao de XP ja guarda a
 * primeira conclusao de cada fase (ADR-005 secao 3). E isso que impede o beneficio
 * retroativo: reabrir uma etapa e reaprovar faz o FaseConcluidaEvent chegar de novo,
 * mas o credito da fase ja existe e este metodo nem roda.
 *
 * Mesmo assim, a concessao confere o que ja deu (existsBy + UNIQUE no banco): a memoria
 * do que foi dado fica do lado de quem da.
 */
@Service
public class ConcessaoDeBeneficioService {

    private final BeneficioRepository beneficioRepository;
    private final BeneficioConcedidoRepository concedidoRepository;
    private final JornadaFacade jornadaFacade;
    private final TurmaFacade turmaFacade;
    private final ApplicationEventPublisher eventPublisher;

    public ConcessaoDeBeneficioService(
            BeneficioRepository beneficioRepository,
            BeneficioConcedidoRepository concedidoRepository,
            JornadaFacade jornadaFacade,
            TurmaFacade turmaFacade,
            ApplicationEventPublisher eventPublisher) {
        this.beneficioRepository = beneficioRepository;
        this.concedidoRepository = concedidoRepository;
        this.jornadaFacade = jornadaFacade;
        this.turmaFacade = turmaFacade;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Os beneficios ATIVOS do professor atual do aluno para esta fase. O professor e o
     * da turma ativa no momento da conclusao (TurmaFacade.professorDoAluno); aluno sem
     * turma nao tem professor e nao recebe nada.
     *
     * Cada concessao gravada publica um BeneficioConcedidoEvent (RF82): o aviso no sino
     * sai depois do commit desta transacao. faseNome so viaja para o texto do aviso.
     *
     * @return quantos beneficios foram concedidos agora.
     */
    @Transactional
    public int concederPelaFase(UUID jornadaId, UUID faseId, String faseNome) {
        Optional<JornadaDTO> jornada = jornadaFacade.obterJornadaPorId(jornadaId);
        if (jornada.isEmpty()) {
            return 0;
        }
        UUID alunoId = jornada.get().alunoId();

        Optional<UUID> professorId = turmaFacade.professorDoAluno(alunoId);
        if (professorId.isEmpty()) {
            return 0;
        }

        List<Beneficio> ativos =
                beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId.get(), faseId);
        int concedidos = 0;
        for (Beneficio beneficio : ativos) {
            if (concedidoRepository.existsByBeneficioIdAndAlunoId(beneficio.getId(), alunoId)) {
                continue;
            }
            BeneficioConcedido concedido = new BeneficioConcedido(beneficio.getId(), alunoId);
            concedidoRepository.save(concedido);
            eventPublisher.publishEvent(
                    new BeneficioConcedidoEvent(concedido.getId(), alunoId, beneficio.getTitulo(), faseNome));
            concedidos++;
        }
        return concedidos;
    }
}
