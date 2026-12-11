package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficioService;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDTO;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Beneficios da Fase 1 cadastrados pelo professor orientador no sistema em 11/12/2026,
 * copiados do banco para virarem o padrao da demonstracao. As outras fases ainda nao
 * tem beneficio padrao: o professor vai mandar depois.
 *
 * Entra pelo BeneficioService, o mesmo caminho da tela, e nao por INSERT direto.
 *
 * So cria se a professora ainda nao tem nenhum beneficio na Fase 1: o seed roda a cada
 * subida do backend, e sem essa guarda duplicaria os beneficios (ou recriaria um que o
 * professor apagou pela tela).
 */
@Component
@Profile("local & demo")
// Depois do catalogo de fases (@Order(2)) e da professora da demonstracao
// (SeedDemoUsuarios, @Order(10)), que este seed procura pelo e-mail.
@Order(25)
public class SeedDemoBeneficios implements ApplicationRunner {

    private static final String EMAIL_PROFESSORA = "profa@ufpr.br";
    private static final int ORDEM_DA_FASE = 1;

    private static final String TITULO_ORIENTACAO =
            "Orientação de 10 minutos com o Professor";
    private static final String DESCRICAO_ORIENTACAO =
            "Você ganhou 10 minutos de orientação OnLine com o Professor. Procure este pelo "
            + "WhatsApp e marque o seu horário de atendimento. Esta orientação norteará a "
            + "fazer a próxima fase.";

    private static final String TITULO_ARTIGO =
            "Liberação de um artigo científico para entender a próxima etapa";
    private static final String DESCRICAO_ARTIGO =
            "Com a conquista do aprendiz de título você tem acesso a um artigo científico "
            + "para entender a próxima etapa, a qual pode servir de modelo para o seu artigo.";

    private final BeneficioService beneficioService;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;

    public SeedDemoBeneficios(
            BeneficioService beneficioService,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade) {
        this.beneficioService = beneficioService;
        this.jornadaFacade = jornadaFacade;
        this.identidadeFacade = identidadeFacade;
    }

    @Override
    public void run(ApplicationArguments args) {
        Optional<UUID> faseId = encontrarFase();
        Optional<UsuarioDTO> professora = identidadeFacade.obterUsuarioPorEmail(EMAIL_PROFESSORA);
        if (faseId.isEmpty() || professora.isEmpty()) {
            return;
        }
        UUID professoraId = professora.get().id();
        if (jaTemBeneficioNaFase(professoraId, faseId.get())) {
            return;
        }

        BeneficioDTO orientacao = beneficioService.criar(
                professoraId, faseId.get(), TITULO_ORIENTACAO, DESCRICAO_ORIENTACAO);
        beneficioService.criar(professoraId, faseId.get(), TITULO_ARTIGO, DESCRICAO_ARTIGO);

        // O professor ligou o resgate pelo WhatsApp neste beneficio. O service recusa
        // ligar sem telefone cadastrado, e a professora da demonstracao nasce sem
        // telefone: nesse caso fica desligado ate ela cadastrar o numero e ligar pela tela.
        boolean professoraTemWhatsapp = identidadeFacade.obterTelefoneWhatsapp(professoraId).isPresent();
        if (professoraTemWhatsapp) {
            beneficioService.ligarResgatePorWhatsapp(orientacao.id(), professoraId);
        }
    }

    private Optional<UUID> encontrarFase() {
        for (FaseResumoDTO fase : jornadaFacade.listarResumosDasFases()) {
            if (fase.ordem() == ORDEM_DA_FASE) {
                return Optional.of(fase.id());
            }
        }
        return Optional.empty();
    }

    private boolean jaTemBeneficioNaFase(UUID professoraId, UUID faseId) {
        List<BeneficioDTO> beneficios = beneficioService.listarDoProfessor(professoraId);
        for (BeneficioDTO beneficio : beneficios) {
            if (beneficio.faseId().equals(faseId)) {
                return true;
            }
        }
        return false;
    }
}
