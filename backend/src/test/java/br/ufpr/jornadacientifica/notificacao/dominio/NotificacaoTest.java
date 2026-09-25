package br.ufpr.jornadacientifica.notificacao.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Regras da entidade: nasce nao lida, e ler de novo nao troca a data da leitura. */
class NotificacaoTest {

    private final UUID alunoId = UUID.randomUUID();

    @Test
    void nasceNaoLida() {
        Notificacao notificacao = nova();

        assertThat(notificacao.isLida()).isFalse();
        assertThat(notificacao.getLidaEm()).isNull();
    }

    @Test
    void marcarComoLidaGuardaAData() {
        Notificacao notificacao = nova();

        notificacao.marcarComoLida();

        assertThat(notificacao.isLida()).isTrue();
        assertThat(notificacao.getLidaEm()).isNotNull();
    }

    @Test
    void lerDeNovoNaoTrocaADataDaPrimeiraLeitura() throws InterruptedException {
        Notificacao notificacao = nova();
        notificacao.marcarComoLida();
        Instant primeiraLeitura = notificacao.getLidaEm();

        Thread.sleep(5);
        notificacao.marcarComoLida();

        assertThat(notificacao.getLidaEm()).isEqualTo(primeiraLeitura);
    }

    @Test
    void sabeQuemEODestinatario() {
        Notificacao notificacao = nova();

        assertThat(notificacao.pertenceA(alunoId)).isTrue();
        assertThat(notificacao.pertenceA(UUID.randomUUID())).isFalse();
    }

    private Notificacao nova() {
        return new Notificacao(
                alunoId, TipoNotificacao.AVALIACAO_APROVADA, "Entrega aprovada: Título",
                "O professor aprovou sua entrega. Veja o parecer.", "/aluno/fases/f/etapas/e/resultado",
                UUID.randomUUID());
    }
}
