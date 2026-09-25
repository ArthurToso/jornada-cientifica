package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.FaseNaTrilhaDTO;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A regra que diz qual fase o aluno retoma pelo dashboard (RF11). Teste puro: sem Spring,
 * sem repository, sem banco.
 */
class SequenciaDeFasesTest {

    @Test
    void jornadaRecemIniciadaTemAPrimeiraFaseComoAtual() {
        FaseNaTrilhaDTO primeira = fase(1, true, "NAO_INICIADA");
        FaseNaTrilhaDTO segunda = fase(2, false, "NAO_INICIADA");
        FaseNaTrilhaDTO terceira = fase(3, false, "NAO_INICIADA");

        UUID atual = SequenciaDeFases.de(List.of(primeira, segunda, terceira)).faseAtual();

        assertThat(atual).isEqualTo(primeira.id());
    }

    @Test
    void aFaseAtualAvancaQuandoAAnteriorEConcluida() {
        FaseNaTrilhaDTO primeira = fase(1, true, "CONCLUIDA");
        FaseNaTrilhaDTO segunda = fase(2, true, "NAO_INICIADA");
        FaseNaTrilhaDTO terceira = fase(3, false, "NAO_INICIADA");

        UUID atual = SequenciaDeFases.de(List.of(primeira, segunda, terceira)).faseAtual();

        assertThat(atual).isEqualTo(segunda.id());
    }

    @Test
    void faseBloqueadaNuncaEAAtual() {
        FaseNaTrilhaDTO primeira = fase(1, true, "EM_ANDAMENTO");
        FaseNaTrilhaDTO segunda = fase(2, false, "NAO_INICIADA");

        UUID atual = SequenciaDeFases.de(List.of(primeira, segunda)).faseAtual();

        assertThat(atual).isEqualTo(primeira.id());
    }

    /**
     * Regra 3 do CLAUDE.md: reabrir uma etapa aprovada tira a fase antiga de CONCLUIDA.
     * O destaque do dashboard precisa continuar na fase mais avancada.
     */
    @Test
    void reabrirUmaFaseAnteriorNaoTrazAFaseAtualDeVolta() {
        FaseNaTrilhaDTO primeira = fase(1, true, "EM_ANDAMENTO");
        FaseNaTrilhaDTO segunda = fase(2, true, "CONCLUIDA");
        FaseNaTrilhaDTO terceira = fase(3, true, "EM_ANDAMENTO");

        UUID atual = SequenciaDeFases.de(List.of(primeira, segunda, terceira)).faseAtual();

        assertThat(atual).isEqualTo(terceira.id());
    }

    @Test
    void naoHaFaseAtualQuandoTudoQueEstaAbertoJaFoiConcluido() {
        FaseNaTrilhaDTO primeira = fase(1, true, "CONCLUIDA");
        FaseNaTrilhaDTO segunda = fase(2, true, "CONCLUIDA");

        UUID atual = SequenciaDeFases.de(List.of(primeira, segunda)).faseAtual();

        assertThat(atual).isNull();
    }

    @Test
    void trilhaSemFaseNenhumaNaoTemFaseAtual() {
        UUID atual = SequenciaDeFases.de(List.of()).faseAtual();

        assertThat(atual).isNull();
    }

    private FaseNaTrilhaDTO fase(int ordem, boolean desbloqueada, String estado) {
        return new FaseNaTrilhaDTO(
                UUID.randomUUID(),
                ordem,
                "Fase " + ordem,
                "Descricao da fase " + ordem,
                60,
                100,
                desbloqueada,
                estado,
                1,
                0,
                List.of());
    }

}
