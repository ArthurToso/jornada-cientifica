package br.ufpr.jornadacientifica.biblioteca.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MaterialTest {

    private final UUID arquivoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    @Test
    void criaMaterialVisivelComMetadadosLimpos() {
        Material material = new Material(
                arquivoId, professorId, faseId, "  Artigo base  ", "  Leitura recomendada.  ", "  Metodologia  ");

        assertThat(material.getTitulo()).isEqualTo("Artigo base");
        assertThat(material.getDescricao()).isEqualTo("Leitura recomendada.");
        assertThat(material.getCategoria()).isEqualTo("Metodologia");
        assertThat(material.isVisivel()).isTrue();
        assertThat(material.pertenceAo(professorId)).isTrue();
    }

    @Test
    void fasePodeSerOpcional() {
        Material material = new Material(
                arquivoId, professorId, null, "Artigo geral", "Leitura recomendada.", null);

        assertThat(material.getFaseId()).isNull();
        assertThat(material.getCategoria()).isNull();
    }

    @Test
    void rejeitaMetadadosObrigatoriosAusentes() {
        assertThatThrownBy(() -> new Material(arquivoId, professorId, faseId, " ", "Descricao", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Material(arquivoId, professorId, faseId, "Titulo", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejeitaIdsObrigatoriosAusentes() {
        assertThatThrownBy(() -> new Material(null, professorId, faseId, "Titulo", "Descricao", null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Material(arquivoId, null, faseId, "Titulo", "Descricao", null))
                .isInstanceOf(NullPointerException.class);
    }
}
