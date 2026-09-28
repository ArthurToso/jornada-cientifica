package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** O estado do uso de um beneficio concedido (RF78): disponivel, utilizado, e o desfazer. */
class BeneficioConcedidoTest {

    private final UUID professorId = UUID.randomUUID();

    @Test
    void nasceDisponivel() {
        BeneficioConcedido concedido = new BeneficioConcedido(UUID.randomUUID(), UUID.randomUUID());

        assertThat(concedido.estaUtilizado()).isFalse();
        assertThat(concedido.getUtilizadoEm()).isNull();
    }

    @Test
    void marcarGuardaADataEQuemMarcou() {
        BeneficioConcedido concedido = new BeneficioConcedido(UUID.randomUUID(), UUID.randomUUID());

        concedido.marcarComoUtilizado(professorId);

        assertThat(concedido.estaUtilizado()).isTrue();
        assertThat(concedido.getUtilizadoEm()).isNotNull();
        assertThat(concedido.getMarcadoPor()).isEqualTo(professorId);
    }

    @Test
    void desfazerVoltaADisponivel() {
        BeneficioConcedido concedido = new BeneficioConcedido(UUID.randomUUID(), UUID.randomUUID());
        concedido.marcarComoUtilizado(professorId);

        concedido.desfazerUso();

        assertThat(concedido.estaUtilizado()).isFalse();
        assertThat(concedido.getMarcadoPor()).isNull();
    }

    @Test
    void naoMarcaDuasVezesNemDesfazOQueNaoFoiMarcado() {
        BeneficioConcedido concedido = new BeneficioConcedido(UUID.randomUUID(), UUID.randomUUID());

        assertThatThrownBy(concedido::desfazerUso).isInstanceOf(IllegalStateException.class);
        concedido.marcarComoUtilizado(professorId);
        assertThatThrownBy(() -> concedido.marcarComoUtilizado(professorId)).isInstanceOf(IllegalStateException.class);
    }
}
