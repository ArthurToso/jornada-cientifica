package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.submissao.api.FeedbackDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoNoHistoricoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.FeedbackRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Monta o historico de uma etapa: todas as submissoes, da mais recente para a mais
 * antiga, cada uma com o feedback que recebeu, e marcando qual delas e o valor do
 * momento (regra 4). Regra 5 — o historico e sempre completo, nada e omitido.
 */
@Service
public class HistoricoSubmissaoService {

    private final SubmissaoRepository submissaoRepository;
    private final FeedbackRepository feedbackRepository;
    private final SubmissaoService submissaoService;

    public HistoricoSubmissaoService(
            SubmissaoRepository submissaoRepository,
            FeedbackRepository feedbackRepository,
            SubmissaoService submissaoService) {
        this.submissaoRepository = submissaoRepository;
        this.feedbackRepository = feedbackRepository;
        this.submissaoService = submissaoService;
    }

    @Transactional(readOnly = true)
    public List<SubmissaoNoHistoricoDTO> listar(UUID jornadaId, UUID etapaId) {
        List<Submissao> submissoes =
                submissaoRepository.findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        if (submissoes.isEmpty()) {
            return List.of();
        }

        // Quem decide qual e o valor do momento e o metodo unico da regra 4 — aqui so
        // marcamos qual das submissoes do historico e aquela.
        Optional<SubmissaoDTO> valorDoMomento = submissaoService.valorDoMomento(jornadaId, etapaId);
        UUID idDoValorDoMomento = valorDoMomento.map(SubmissaoDTO::id).orElse(null);

        Map<UUID, FeedbackDTO> feedbackPorSubmissao = carregarFeedbacks(submissoes);

        List<SubmissaoNoHistoricoDTO> historico = new ArrayList<>();
        for (Submissao submissao : submissoes) {
            historico.add(new SubmissaoNoHistoricoDTO(
                    submissao.getId(),
                    submissao.getNumeroVersao(),
                    submissao.getFormato().name(),
                    submissao.getConteudo(),
                    submissao.getTamanhoCaracteres(),
                    submissaoService.listarArquivosDe(submissao),
                    submissao.getEnviadaEm(),
                    submissao.getId().equals(idDoValorDoMomento),
                    feedbackPorSubmissao.get(submissao.getId())));
        }
        return historico;
    }

    private Map<UUID, FeedbackDTO> carregarFeedbacks(List<Submissao> submissoes) {
        List<UUID> ids = new ArrayList<>();
        for (Submissao submissao : submissoes) {
            ids.add(submissao.getId());
        }

        Map<UUID, FeedbackDTO> feedbackPorSubmissao = new HashMap<>();
        List<Feedback> feedbacks = feedbackRepository.findBySubmissaoIdIn(ids);
        for (Feedback feedback : feedbacks) {
            feedbackPorSubmissao.put(feedback.getSubmissaoId(), FeedbackDTO.de(feedback));
        }
        return feedbackPorSubmissao;
    }
}
