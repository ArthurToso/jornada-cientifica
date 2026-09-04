package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TabelaDeNiveisTest {

    private final TabelaDeNiveis tabelaDeNiveis = new TabelaDeNiveis(List.of(
            new Nivel(1, "Iniciante", 0),
            new Nivel(2, "Aprendiz", 70),
            new Nivel(3, "Pesquisador", 200)));

    @Test
    void deveRecusarTabelaVazia() {
        assertThatThrownBy(() -> new TabelaDeNiveis(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void devePosicionarNoPrimeiroNivelComXpZero() {
        assertThat(tabelaDeNiveis.nivelDe(0).getNumero()).isEqualTo(1);
    }

    @Test
    void devePosicionarNoUltimoDegrauQueCabeNoXp() {
        assertThat(tabelaDeNiveis.nivelDe(69).getNumero()).isEqualTo(1);
        assertThat(tabelaDeNiveis.nivelDe(70).getNumero()).isEqualTo(2);
        assertThat(tabelaDeNiveis.nivelDe(199).getNumero()).isEqualTo(2);
        assertThat(tabelaDeNiveis.nivelDe(200).getNumero()).isEqualTo(3);
        assertThat(tabelaDeNiveis.nivelDe(5000).getNumero()).isEqualTo(3);
    }

    @Test
    void deveApontarODegrauSeguinte() {
        assertThat(tabelaDeNiveis.proximoDepoisDe(1)).isPresent();
        assertThat(tabelaDeNiveis.proximoDepoisDe(1).get().getNumero()).isEqualTo(2);
    }

    @Test
    void naoDeveApontarDegrauSeguinteNoUltimoNivel() {
        assertThat(tabelaDeNiveis.proximoDepoisDe(3)).isEmpty();
    }

    @Test
    void deveListarOsNiveisAtravessadosNumaSubida() {
        List<Nivel> alcancados = tabelaDeNiveis.niveisAlcancadosEntre(1, 3);

        assertThat(alcancados).extracting(Nivel::getNumero).containsExactly(2, 3);
    }

    @Test
    void naoDeveListarNivelNenhumQuandoNaoHouveSubida() {
        assertThat(tabelaDeNiveis.niveisAlcancadosEntre(2, 2)).isEmpty();
    }
}
