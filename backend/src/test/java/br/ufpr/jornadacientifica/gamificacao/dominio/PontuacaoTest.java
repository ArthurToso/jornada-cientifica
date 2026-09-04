package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PontuacaoTest {

    private final TabelaDeNiveis tabelaDeNiveis = new TabelaDeNiveis(List.of(
            new Nivel(1, "Iniciante", 0),
            new Nivel(2, "Aprendiz", 70),
            new Nivel(3, "Pesquisador", 200)));

    @Test
    void deveNascerComXpZeradoNoPrimeiroNivel() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        assertThat(pontuacao.getXpTotal()).isZero();
        assertThat(pontuacao.getNivelNumero()).isEqualTo(1);
    }

    @Test
    void deveAcumularXpAoCreditarVariasVezes() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        pontuacao.creditar(20, tabelaDeNiveis);
        pontuacao.creditar(30, tabelaDeNiveis);

        assertThat(pontuacao.getXpTotal()).isEqualTo(50);
    }

    @Test
    void naoDevePermitirCreditarXpNegativo() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        assertThatThrownBy(() -> pontuacao.creditar(-10, tabelaDeNiveis))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void naoDeveSubirDeNivelAntesDoLimiar() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        SubidaDeNivel subida = pontuacao.creditar(69, tabelaDeNiveis);

        assertThat(subida.houveSubida()).isFalse();
        assertThat(pontuacao.getNivelNumero()).isEqualTo(1);
    }

    /** O limiar e inclusivo: exatamente 70 XP ja e o nivel 2. */
    @Test
    void deveSubirDeNivelExatamenteNoLimiar() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        SubidaDeNivel subida = pontuacao.creditar(70, tabelaDeNiveis);

        assertThat(subida.houveSubida()).isTrue();
        assertThat(subida.de()).isEqualTo(1);
        assertThat(subida.para()).isEqualTo(2);
        assertThat(pontuacao.getNivelNumero()).isEqualTo(2);
    }

    @Test
    void devePularDoisNiveisNumCreditoUnico() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        SubidaDeNivel subida = pontuacao.creditar(250, tabelaDeNiveis);

        assertThat(subida.de()).isEqualTo(1);
        assertThat(subida.para()).isEqualTo(3);
    }

    @Test
    void deveFicarNoUltimoNivelAcimaDoMaiorLimiar() {
        Pontuacao pontuacao = new Pontuacao(UUID.randomUUID(), tabelaDeNiveis);

        pontuacao.creditar(9999, tabelaDeNiveis);

        assertThat(pontuacao.getNivelNumero()).isEqualTo(3);
    }
}
