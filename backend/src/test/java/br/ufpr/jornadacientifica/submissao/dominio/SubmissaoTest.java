package br.ufpr.jornadacientifica.submissao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissaoTest {

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    @Test
    void deveCriarSubmissaoDeTextoComTamanhoCaracteresCalculadoAutomaticamente() {
        Submissao submissao =
                Submissao.deTextoCurto(jornadaId, etapaId, 1, "Meu Titulo", alunoId);

        assertThat(submissao.getId()).isNotNull();
        assertThat(submissao.getJornadaId()).isEqualTo(jornadaId);
        assertThat(submissao.getEtapaId()).isEqualTo(etapaId);
        assertThat(submissao.getNumeroVersao()).isEqualTo(1);
        assertThat(submissao.getFormato()).isEqualTo(FormatoConteudo.TEXTO_CURTO);
        assertThat(submissao.getConteudo()).isEqualTo("Meu Titulo");
        assertThat(submissao.getTamanhoCaracteres()).isEqualTo("Meu Titulo".length());
        assertThat(submissao.getEnviadaEm()).isNotNull();
        assertThat(submissao.getEnviadaPor()).isEqualTo(alunoId);
    }

    @Test
    void naoDevePermitirCriarSubmissaoDeTextoSemCamposObrigatorios() {
        assertThatThrownBy(() ->
                Submissao.deTextoCurto(null, etapaId, 1, "Titulo", alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() ->
                Submissao.deTextoCurto(jornadaId, null, 1, "Titulo", alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() ->
                Submissao.deTextoCurto(jornadaId, etapaId, 1, null, alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() ->
                Submissao.deTextoCurto(jornadaId, etapaId, 1, "Titulo", null))
                .isInstanceOf(NullPointerException.class);
    }

    /**
     * A producao de uma submissao de arquivos SAO os arquivos: nao ha texto, e por isso
     * conteudo fica nulo. E o unico formato em que isso e valido — a coluna conteudo
     * deixou de ser NOT NULL na V9 exatamente por causa deste caso.
     */
    @Test
    void deveCriarSubmissaoDeArquivosSemConteudoDeTexto() {
        Submissao submissao = Submissao.deArquivos(jornadaId, etapaId, 1, alunoId);

        assertThat(submissao.getFormato()).isEqualTo(FormatoConteudo.ARQUIVOS);
        assertThat(submissao.getConteudo()).isNull();
        assertThat(submissao.getTamanhoCaracteres()).isZero();
        assertThat(submissao.getNumeroVersao()).isEqualTo(1);
        assertThat(submissao.getEnviadaPor()).isEqualTo(alunoId);
    }

    @Test
    void naoDevePermitirCriarSubmissaoDeArquivosSemCamposObrigatorios() {
        assertThatThrownBy(() -> Submissao.deArquivos(null, etapaId, 1, alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Submissao.deArquivos(jornadaId, null, 1, alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Submissao.deArquivos(jornadaId, etapaId, 1, null))
                .isInstanceOf(NullPointerException.class);
    }

    /**
     * O tamanho de uma submissao rica e o do TEXTO, nunca o do JSON que o carrega.
     * Sem isso os limites configurados na etapa nao querem dizer nada.
     */
    @Test
    void deveCriarSubmissaoDeTextoRicoComTamanhoDoTextoSimples() {
        String delta = "{\"ops\":[{\"insert\":\"Ola\"}]}";

        Submissao submissao = Submissao.deTextoRico(jornadaId, etapaId, 1, delta, 3, alunoId);

        assertThat(submissao.getFormato()).isEqualTo(FormatoConteudo.TEXTO_RICO);
        assertThat(submissao.getConteudo()).isEqualTo(delta);
        assertThat(submissao.getTamanhoCaracteres()).isEqualTo(3);
    }
}
