package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.FraseDaJornadaService;
import br.ufpr.jornadacientifica.gamificacao.api.TrechoDaFraseDTO;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Frase de exemplo da jornada no perfil local (JC0129): "Grandes ideias merecem ser
 * escritas." — um trecho por fase, na ordem.
 *
 * So preenche fase SEM trecho: se o professor ja trocou algum pela tela, o seed nao
 * desfaz a troca a cada reinicio.
 *
 * Entra pelo FraseDaJornadaService, o mesmo caminho da tela, e nao por INSERT direto.
 */
@Component
@Profile("local")
// Depois do catalogo de fases (@Order(2)), que este seed le pela JornadaFacade.
@Order(3)
public class SeedFraseLocal implements ApplicationRunner {

    private static final String[] TRECHOS = {"Grandes", "ideias", "merecem", "ser", "escritas."};

    private final FraseDaJornadaService fraseDaJornadaService;

    public SeedFraseLocal(FraseDaJornadaService fraseDaJornadaService) {
        this.fraseDaJornadaService = fraseDaJornadaService;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<TrechoDaFraseDTO> fases = fraseDaJornadaService.listarParaProfessor();
        for (TrechoDaFraseDTO fase : fases) {
            int posicao = fase.faseOrdem() - 1;
            boolean temTrechoDeExemplo = posicao >= 0 && posicao < TRECHOS.length;
            if (fase.texto() == null && temTrechoDeExemplo) {
                fraseDaJornadaService.salvar(fase.faseId(), TRECHOS[posicao]);
            }
        }
    }
}
