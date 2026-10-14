package br.ufpr.jornadacientifica.comunidade.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ComentarioTest {

    private final UUID postagemId = UUID.randomUUID();
    private final UUID autorId = UUID.randomUUID();
    private final Instant agora = Instant.parse("2026-10-13T12:00:00Z");

    @Test
    void comentaGuardandoOTextoSemEspacosNasPontas() {
        Comentario comentario = Comentario.comentar(postagemId, autorId, "  Também fiquei nessa dúvida.  ", agora);

        assertThat(comentario.getId()).isNotNull();
        assertThat(comentario.getPostagemId()).isEqualTo(postagemId);
        assertThat(comentario.getAutorId()).isEqualTo(autorId);
        assertThat(comentario.getConteudo()).isEqualTo("Também fiquei nessa dúvida.");
        assertThat(comentario.getPublicadoEm()).isEqualTo(agora);
    }

    @Test
    void recusaComentarioVazio() {
        assertThatThrownBy(() -> Comentario.comentar(postagemId, autorId, "", agora))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaComentarioSoComEspacos() {
        assertThatThrownBy(() -> Comentario.comentar(postagemId, autorId, "   \n  ", agora))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** RF64: 500 cabem. */
    @Test
    void aceitaExatamente500Caracteres() {
        String texto = "a".repeat(Comentario.TAMANHO_MAXIMO);

        Comentario comentario = Comentario.comentar(postagemId, autorId, texto, agora);

        assertThat(comentario.getConteudo()).hasSize(500);
    }

    /** RF64: 501 nao cabem. */
    @Test
    void recusa501Caracteres() {
        String texto = "a".repeat(Comentario.TAMANHO_MAXIMO + 1);

        assertThatThrownBy(() -> Comentario.comentar(postagemId, autorId, texto, agora))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("500");
    }

    /** Os espacos das pontas nao contam: a tela faz a mesma conta (jc-campo-texto). */
    @Test
    void espacosNasPontasNaoContamParaOLimite() {
        String texto = "   " + "a".repeat(Comentario.TAMANHO_MAXIMO) + "   ";

        Comentario comentario = Comentario.comentar(postagemId, autorId, texto, agora);

        assertThat(comentario.getConteudo()).hasSize(500);
    }

    // --- quem pode excluir (JC0060, RF46, RF47) ---------------------------------

    @Test
    void oAutorPodeExcluir() {
        Comentario item = Comentario.comentar(postagemId, autorId, "Oi", agora);

        assertThat(item.podeSerExcluidoPor(autorId, false)).isTrue();
    }

    @Test
    void outroAlunoNaoPodeExcluir() {
        Comentario item = Comentario.comentar(postagemId, autorId, "Oi", agora);

        assertThat(item.podeSerExcluidoPor(UUID.randomUUID(), false)).isFalse();
    }

    @Test
    void qualquerProfessorPodeExcluir() {
        Comentario item = Comentario.comentar(postagemId, autorId, "Oi", agora);

        assertThat(item.podeSerExcluidoPor(UUID.randomUUID(), true)).isTrue();
    }
}
