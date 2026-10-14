package br.ufpr.jornadacientifica.comunidade.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PostagemTest {

    private static final String DELTA = "{\"ops\":[{\"insert\":\"Duvida sobre o titulo\\n\"}]}";

    private final UUID autorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();
    private final Instant agora = Instant.parse("2026-10-10T12:00:00Z");

    @Test
    void publicaComTituloSemEspacosNasPontas() {
        Postagem postagem = Postagem.publicar(autorId, faseId, "  Como escolher o titulo?  ", DELTA, agora);

        assertThat(postagem.getId()).isNotNull();
        assertThat(postagem.getAutorId()).isEqualTo(autorId);
        assertThat(postagem.getFaseId()).isEqualTo(faseId);
        assertThat(postagem.getTitulo()).isEqualTo("Como escolher o titulo?");
        assertThat(postagem.getConteudo()).isEqualTo(DELTA);
        assertThat(postagem.getPublicadaEm()).isEqualTo(agora);
    }

    @Test
    void recusaTituloEmBranco() {
        assertThatThrownBy(() -> Postagem.publicar(autorId, faseId, "   ", DELTA, agora))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("titulo");
    }

    @Test
    void recusaTituloAcimaDoLimite() {
        String titulo = "a".repeat(Postagem.TAMANHO_MAXIMO_DO_TITULO + 1);

        assertThatThrownBy(() -> Postagem.publicar(autorId, faseId, titulo, DELTA, agora))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("titulo");
    }

    @Test
    void aceitaTituloNoLimiteExato() {
        String titulo = "a".repeat(Postagem.TAMANHO_MAXIMO_DO_TITULO);

        Postagem postagem = Postagem.publicar(autorId, faseId, titulo, DELTA, agora);

        assertThat(postagem.getTitulo()).hasSize(Postagem.TAMANHO_MAXIMO_DO_TITULO);
    }

    @Test
    void recusaPostagemSemFase() {
        assertThatThrownBy(() -> Postagem.publicar(autorId, null, "Titulo", DELTA, agora))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fase");
    }

    @Test
    void recusaConteudoVazio() {
        assertThatThrownBy(() -> Postagem.publicar(autorId, faseId, "Titulo", "", agora))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("conteudo");
    }

    // --- quem pode excluir (JC0060, RF46, RF47) ---------------------------------

    @Test
    void oAutorPodeExcluir() {
        Postagem item = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);

        assertThat(item.podeSerExcluidaPor(autorId, false)).isTrue();
    }

    @Test
    void outroAlunoNaoPodeExcluir() {
        Postagem item = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);

        assertThat(item.podeSerExcluidaPor(UUID.randomUUID(), false)).isFalse();
    }

    @Test
    void qualquerProfessorPodeExcluir() {
        Postagem item = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);

        assertThat(item.podeSerExcluidaPor(UUID.randomUUID(), true)).isTrue();
    }

    // --- fixacao (JC0061, RF61) ------------------------------------------------

    @Test
    void nasceSemFixacao() {
        Postagem postagem = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);

        assertThat(postagem.isFixada()).isFalse();
        assertThat(postagem.getFixadaEm()).isNull();
    }

    @Test
    void fixarGuardaQuando() {
        Postagem postagem = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);
        Instant depois = agora.plusSeconds(60);

        postagem.fixar(depois);

        assertThat(postagem.isFixada()).isTrue();
        assertThat(postagem.getFixadaEm()).isEqualTo(depois);
    }

    /** Um segundo clique em "Fixar" nao faz a postagem pular para cima das outras. */
    @Test
    void fixarDeNovoMantemADataDaPrimeiraVez() {
        Postagem postagem = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);
        postagem.fixar(agora.plusSeconds(60));

        postagem.fixar(agora.plusSeconds(3600));

        assertThat(postagem.getFixadaEm()).isEqualTo(agora.plusSeconds(60));
    }

    @Test
    void desafixarLimpaAData() {
        Postagem postagem = Postagem.publicar(autorId, faseId, "Titulo", DELTA, agora);
        postagem.fixar(agora);

        postagem.desafixar();

        assertThat(postagem.isFixada()).isFalse();
        assertThat(postagem.getFixadaEm()).isNull();
    }
}
