package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** O beneficio do professor (RF76): nasce ativo, desativa e reativa, troca de anexo. */
class BeneficioTest {

    private final UUID professorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    private Beneficio novo() {
        return new Beneficio(professorId, faseId, "  Ponto extra  ", "Meio ponto na nota final.");
    }

    @Test
    void nasceAtivoSemAnexoEComOTituloLimpo() {
        Beneficio beneficio = novo();

        assertThat(beneficio.isAtivo()).isTrue();
        assertThat(beneficio.getAnexoId()).isNull();
        assertThat(beneficio.getTitulo()).isEqualTo("Ponto extra");
        assertThat(beneficio.pertenceAo(professorId)).isTrue();
        assertThat(beneficio.pertenceAo(UUID.randomUUID())).isFalse();
    }

    @Test
    void tituloEDescricaoSaoObrigatorios() {
        assertThatThrownBy(() -> new Beneficio(professorId, faseId, "  ", "Descrição."))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Beneficio(professorId, faseId, "Título", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void faseEObrigatoria() {
        assertThatThrownBy(() -> new Beneficio(professorId, null, "Título", "Descrição."))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void tituloNaoPassaDoLimite() {
        String comprido = "x".repeat(Beneficio.TAMANHO_MAXIMO_DO_TITULO + 1);

        assertThatThrownBy(() -> new Beneficio(professorId, faseId, comprido, "Descrição."))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void desativaEReativa() {
        Beneficio beneficio = novo();

        beneficio.desativar();
        assertThat(beneficio.isAtivo()).isFalse();

        beneficio.reativar();
        assertThat(beneficio.isAtivo()).isTrue();
    }

    @Test
    void editarTrocaFaseTituloEDescricao() {
        Beneficio beneficio = novo();
        UUID outraFase = UUID.randomUUID();

        beneficio.editar(outraFase, "Orientação individual", "Uma conversa de 30 minutos.");

        assertThat(beneficio.getFaseId()).isEqualTo(outraFase);
        assertThat(beneficio.getTitulo()).isEqualTo("Orientação individual");
    }

    /** Trocar devolve o anexo anterior, para quem chamou apaga-lo do modulo arquivo. */
    @Test
    void trocarERemoverAnexoDevolvemOAnterior() {
        Beneficio beneficio = novo();
        UUID primeiro = UUID.randomUUID();
        UUID segundo = UUID.randomUUID();

        assertThat(beneficio.trocarAnexo(primeiro)).isNull();
        assertThat(beneficio.trocarAnexo(segundo)).isEqualTo(primeiro);
        assertThat(beneficio.removerAnexo()).isEqualTo(segundo);
        assertThat(beneficio.getAnexoId()).isNull();
        assertThat(beneficio.removerAnexo()).isNull();
    }
}
