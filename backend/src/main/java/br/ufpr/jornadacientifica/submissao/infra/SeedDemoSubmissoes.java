package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.aplicacao.FeedbackService;
import br.ufpr.jornadacientifica.submissao.aplicacao.SubmissaoService;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Estado dos tres alunos da demonstracao na etapa "Titulo do Artigo".
 *
 *   aluno1 — jornada criada e vazia. E o usuario para percorrer o fluxo do zero.
 *   aluno2 — v1 com revisao solicitada, v2 aprovada, v3 em analise. E o usuario que
 *            mostra a tela de historico cheia. Como a v3 foi enviada depois de a v2
 *            ter sido aprovada, ele tambem demonstra a regra 3 ao vivo: a etapa voltou
 *            para EM_ANALISE e o XP ja concedido continua la.
 *   aluno3 — uma submissao em analise, para a fila do professor ter mais de um item.
 *
 * Tudo passa por SubmissaoService e FeedbackService, os mesmos servicos que os
 * controllers chamam. Consequencia importante: a ordem abaixo NAO e decorativa. O
 * FeedbackService recusa avaliar uma versao que ja foi superada, entao cada avaliacao
 * acontece enquanto aquela versao ainda e a mais recente.
 *
 * Desde a V41 o titulo e TEXTO_RICO: os textos abaixo sao embrulhados num Delta de uma
 * linha (comoDelta) antes de enviar, porque o SubmissaoService recusa texto puro numa
 * etapa de texto rico. Banco ja semeado nao e tocado — as versoes antigas continuam
 * TEXTO_CURTO, e quem le decide pelo formato gravado em cada submissao.
 */
@Component
@Profile("local & demo")
@Order(30)
public class SeedDemoSubmissoes implements ApplicationRunner {

    /**
     * Os e-mails sao redeclarados aqui, e nao importados de SeedDemoUsuarios: aquela
     * classe mora em identidade.infra, e este modulo nao pode importar o infra de
     * outro modulo (secao 5 do CLAUDE.md). Duplicar tres constantes custa menos que
     * furar a fronteira que o trabalho inteiro defende.
     */
    private static final String EMAIL_PROFESSORA = "profa@ufpr.br";
    private static final String EMAIL_ALUNO_1 = "aluno1@ufpr.br";
    private static final String EMAIL_ALUNO_2 = "aluno2@ufpr.br";
    private static final String EMAIL_ALUNO_3 = "aluno3@ufpr.br";

    private static final int ORDEM_DA_FASE_1 = 1;

    private static final String TITULO_V1 =
            "Estudo sobre jogos na educação e como eles ajudam os alunos a aprender mais "
                    + "nas aulas online e reter informações importantes";

    private static final String FEEDBACK_V1 =
            "O título está muito descritivo e longo. Tente focar no escopo exato "
                    + "(por exemplo: Ensino Superior) e usar termos acadêmicos mais precisos "
                    + "(\"Gamificação\" em vez de \"jogos\"). Além disso, o problema central "
                    + "— a retenção — precisa aparecer logo no início, e não no fim da frase.";

    private static final String TITULO_V2 =
            "Impactos da Gamificação na Retenção de Aprendizado em Ambientes Virtuais "
                    + "de Ensino Superior";

    private static final String FEEDBACK_V2 =
            "Excelente reescrita. O escopo ficou explícito, os termos estão corretos e o "
                    + "problema central aparece logo no começo. Aprovado — pode seguir para "
                    + "a próxima fase.";

    private static final String TITULO_V3 =
            "Impactos da Gamificação na Retenção de Aprendizagem em Ambientes Virtuais "
                    + "do Ensino Superior: um estudo de caso";

    private static final String TITULO_ALUNO_3 =
            "Aplicação de Metodologias Ativas no Ensino de Programação para Estudantes "
                    + "de Graduação em Computação";

    private final SubmissaoService submissaoService;
    private final FeedbackService feedbackService;
    private final SubmissaoRepository submissaoRepository;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;
    private final ObjectMapper objectMapper;

    public SeedDemoSubmissoes(
            SubmissaoService submissaoService,
            FeedbackService feedbackService,
            SubmissaoRepository submissaoRepository,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade,
            ObjectMapper objectMapper) {
        this.submissaoService = submissaoService;
        this.feedbackService = feedbackService;
        this.submissaoRepository = submissaoRepository;
        this.jornadaFacade = jornadaFacade;
        this.identidadeFacade = identidadeFacade;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<EtapaDTO> etapas = jornadaFacade.listarEtapasDaFase(ORDEM_DA_FASE_1);
        if (etapas.isEmpty()) {
            return;
        }
        UUID etapaId = etapas.get(0).id();

        Optional<UUID> professoraId = resolverUsuario(EMAIL_PROFESSORA);
        if (professoraId.isEmpty()) {
            return;
        }

        prepararAluno1();
        prepararAluno2(etapaId, professoraId.get());
        prepararAluno3(etapaId);
    }

    /** Jornada criada e vazia: nenhuma submissao, nenhum XP, tudo NAO_INICIADA. */
    private void prepararAluno1() {
        resolverUsuario(EMAIL_ALUNO_1).ifPresent(jornadaFacade::obterOuIniciarJornada);
    }

    private void prepararAluno2(UUID etapaId, UUID professoraId) {
        Optional<UUID> alunoId = resolverUsuario(EMAIL_ALUNO_2);
        if (alunoId.isEmpty()) {
            return;
        }
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(alunoId.get());
        if (jaTemSubmissao(jornada.id(), etapaId)) {
            return;
        }

        SubmissaoDTO v1 = submissaoService.registrarSubmissao(
                jornada.id(), etapaId, alunoId.get(), comoDelta(TITULO_V1));
        feedbackService.avaliar(v1.id(), professoraId, Decisao.REVISAO_NECESSARIA, FEEDBACK_V1);

        SubmissaoDTO v2 = submissaoService.registrarSubmissao(
                jornada.id(), etapaId, alunoId.get(), comoDelta(TITULO_V2));
        feedbackService.avaliar(v2.id(), professoraId, Decisao.APROVADO, FEEDBACK_V2);

        // Reenvio depois da aprovacao: a etapa volta para EM_ANALISE e o XP fica.
        submissaoService.registrarSubmissao(jornada.id(), etapaId, alunoId.get(), comoDelta(TITULO_V3));
    }

    private void prepararAluno3(UUID etapaId) {
        Optional<UUID> alunoId = resolverUsuario(EMAIL_ALUNO_3);
        if (alunoId.isEmpty()) {
            return;
        }
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(alunoId.get());
        if (jaTemSubmissao(jornada.id(), etapaId)) {
            return;
        }
        submissaoService.registrarSubmissao(jornada.id(), etapaId, alunoId.get(), comoDelta(TITULO_ALUNO_3));
    }

    /**
     * Um paragrafo so, sem formatacao. A quebra de linha final e obrigatoria: todo
     * Delta do Quill termina com a quebra da ultima linha. O ObjectMapper monta o JSON
     * para que aspas ou barras no texto saiam escapadas.
     */
    private String comoDelta(String texto) {
        Map<String, Object> operacao = Map.of("insert", texto + "\n");
        Map<String, Object> delta = Map.of("ops", List.of(operacao));
        try {
            return objectMapper.writeValueAsString(delta);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Nao foi possivel montar o Delta da demonstracao.", e);
        }
    }

    private Optional<UUID> resolverUsuario(String email) {
        return identidadeFacade.obterUsuarioPorEmail(email).map(UsuarioDTO::id);
    }

    /** Torna o seed repetivel: subir de novo sem recriar o banco nao duplica versoes. */
    private boolean jaTemSubmissao(UUID jornadaId, UUID etapaId) {
        return submissaoRepository
                .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId)
                .isPresent();
    }
}
