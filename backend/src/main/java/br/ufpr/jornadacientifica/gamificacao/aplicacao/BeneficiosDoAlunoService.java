package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioConquistadoDTO;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDaFaseDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Os beneficios vistos pelo aluno (RF13, RF77). O alunoId vem sempre do token: o aluno
 * so enxerga os proprios (regra 6).
 */
@Service
public class BeneficiosDoAlunoService {

    private final BeneficioRepository beneficioRepository;
    private final BeneficioConcedidoRepository concedidoRepository;
    private final TurmaFacade turmaFacade;
    private final ArquivoFacade arquivoFacade;

    public BeneficiosDoAlunoService(
            BeneficioRepository beneficioRepository,
            BeneficioConcedidoRepository concedidoRepository,
            TurmaFacade turmaFacade,
            ArquivoFacade arquivoFacade) {
        this.beneficioRepository = beneficioRepository;
        this.concedidoRepository = concedidoRepository;
        this.turmaFacade = turmaFacade;
        this.arquivoFacade = arquivoFacade;
    }

    /** Os que o aluno ganhou, do mais antigo para o mais novo: a secao de Conquistas. */
    @Transactional(readOnly = true)
    public List<BeneficioConquistadoDTO> listarConquistados(UUID alunoId) {
        List<BeneficioConquistadoDTO> resultado = new ArrayList<>();
        for (BeneficioConcedido concedido : concedidoRepository.findByAlunoIdOrderByConcedidoEmAsc(alunoId)) {
            Optional<Beneficio> beneficio = beneficioRepository.findById(concedido.getBeneficioId());
            if (beneficio.isEmpty()) {
                // Nao acontece: a FK de gam_beneficio_concedido impede apagar o beneficio.
                continue;
            }
            resultado.add(new BeneficioConquistadoDTO(
                    beneficio.get().getId(),
                    beneficio.get().getFaseId(),
                    beneficio.get().getTitulo(),
                    beneficio.get().getDescricao(),
                    anexoDe(beneficio.get()),
                    concedido.getConcedidoEm(),
                    concedido.getUtilizadoEm()));
        }
        return resultado;
    }

    /**
     * O que o aluno ganha ao concluir esta fase (RF13): primeiro os que ele ja ganhou
     * nela — mesmo que depois o professor tenha desativado, ou que ele tenha trocado de
     * turma —, depois os ativos do professor atual que ele ainda nao tem.
     */
    @Transactional(readOnly = true)
    public List<BeneficioDaFaseDTO> listarDaFase(UUID alunoId, UUID faseId) {
        List<BeneficioDaFaseDTO> resultado = new ArrayList<>();
        Set<UUID> jaConquistados = new HashSet<>();

        for (BeneficioConcedido concedido : concedidoRepository.findByAlunoIdOrderByConcedidoEmAsc(alunoId)) {
            Optional<Beneficio> beneficio = beneficioRepository.findById(concedido.getBeneficioId());
            if (beneficio.isPresent() && beneficio.get().getFaseId().equals(faseId)) {
                jaConquistados.add(beneficio.get().getId());
                resultado.add(montarDaFase(beneficio.get(), true));
            }
        }

        Optional<UUID> professorId = turmaFacade.professorDoAluno(alunoId);
        if (professorId.isEmpty()) {
            return resultado;
        }
        List<Beneficio> ativos =
                beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId.get(), faseId);
        for (Beneficio beneficio : ativos) {
            if (!jaConquistados.contains(beneficio.getId())) {
                resultado.add(montarDaFase(beneficio, false));
            }
        }
        return resultado;
    }

    private BeneficioDaFaseDTO montarDaFase(Beneficio beneficio, boolean conquistado) {
        return new BeneficioDaFaseDTO(
                beneficio.getId(), beneficio.getTitulo(), beneficio.getDescricao(), anexoDe(beneficio), conquistado);
    }

    private ArquivoDTO anexoDe(Beneficio beneficio) {
        if (beneficio.getAnexoId() == null) {
            return null;
        }
        Optional<ArquivoDTO> metadado = arquivoFacade.obterMetadado(beneficio.getAnexoId());
        if (metadado.isEmpty()) {
            return null;
        }
        return metadado.get();
    }
}
