package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * A regra de sequencia entre as etapas de uma fase (RF25). Teste de dominio puro: sem
 * Spring, sem repository, sem banco.
 */
class SequenciaDeEtapasTest {

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    private Etapa artigos;
    private Etapa introducao;
    private Etapa fundamentacao;

    @BeforeEach
    void configurarFaseComTresEtapas() {
        artigos = criarEtapa(1, "Artigos de Referência");
        introducao = criarEtapa(2, "Introdução");
        fundamentacao = criarEtapa(3, "Fundamentação Teórica");
    }

    @Test
    void aPrimeiraEtapaDaFaseNasceLiberada() {
        SequenciaDeEtapas sequencia = sequenciaCom();

        assertThat(sequencia.liberada(artigos.getId())).isTrue();
    }

    @Test
    void aFaseDeUmaEtapaSoContinuaFuncionandoComoAntes() {
        Etapa titulo = criarEtapa(1, "Título do Artigo");
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(List.of(titulo), List.of());

        assertThat(sequencia.liberada(titulo.getId())).isTrue();
        assertThat(sequencia.etapaAtual()).isEqualTo(titulo.getId());
    }

    @Test
    void aSegundaEtapaFicaBloqueadaEnquantoAPrimeiraNaoFoiEnviada() {
        SequenciaDeEtapas sequencia = sequenciaCom();

        assertThat(sequencia.liberada(introducao.getId())).isFalse();
        assertThat(sequencia.liberada(fundamentacao.getId())).isFalse();
    }

    /**
     * O ponto da JC0089: enviar nao basta. Com os artigos so entregues e esperando o
     * professor, a Introducao continua fechada.
     */
    @Test
    void aSegundaEtapaFicaBloqueadaComAPrimeiraAindaEmAnalise() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos);

        assertThat(progressoDosArtigos.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(sequencia.liberada(introducao.getId())).isFalse();
    }

    @Test
    void aSegundaEtapaFicaBloqueadaComAPrimeiraEmRevisaoENuncaAprovada() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);
        progressoDosArtigos.solicitarRevisao();

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos);

        assertThat(sequencia.liberada(introducao.getId())).isFalse();
    }

    @Test
    void aSegundaEtapaLiberaQuandoAPrimeiraEAprovada() {
        SequenciaDeEtapas sequencia = sequenciaCom(aprovada(artigos));

        assertThat(sequencia.liberada(introducao.getId())).isTrue();
    }

    @Test
    void aTerceiraEtapaSegueBloqueadaQuandoSoAPrimeiraFoiAprovada() {
        SequenciaDeEtapas sequencia = sequenciaCom(aprovada(artigos));

        assertThat(sequencia.liberada(fundamentacao.getId())).isFalse();
    }

    /**
     * Regra 3 do CLAUDE.md: o aluno pode reabrir uma etapa ja aprovada. Como a liberacao
     * olha "ja foi aprovada ALGUMA VEZ" — e disso nao se volta —, reabrir a primeira nao
     * fecha a porta da segunda. Aqui a segunda nem foi comecada, entao quem segura a
     * porta aberta e so a aprovacao antiga da primeira.
     */
    @Test
    void reabrirAPrimeiraEtapaNaoRetrancaASegunda() {
        ProgressoEtapa progressoDosArtigos = aprovada(artigos);
        progressoDosArtigos.registrarEnvio();

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos);

        assertThat(progressoDosArtigos.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(sequencia.liberada(introducao.getId())).isTrue();
    }

    /**
     * Protecao de quem avancou pela regra antiga (JC0075, "basta enviar"): a Introducao
     * foi enviada com os artigos ainda em analise. Ela continua liberada, senao o aluno
     * perderia acesso a uma producao que ja entregou.
     */
    @Test
    void etapaQueJaTemSubmissaoContinuaLiberadaMesmoSemAAnteriorAprovada() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);
        ProgressoEtapa progressoDaIntroducao = enviada(introducao);

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos, progressoDaIntroducao);

        assertThat(sequencia.liberada(introducao.getId())).isTrue();
        assertThat(sequencia.liberada(fundamentacao.getId())).isFalse();
    }

    @Test
    void aEtapaAtualEAPrimeiraQuandoOAlunoAindaNaoFezNada() {
        SequenciaDeEtapas sequencia = sequenciaCom();

        assertThat(sequencia.etapaAtual()).isEqualTo(artigos.getId());
    }

    @Test
    void aEtapaAtualPulaAsJaAprovadas() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);
        progressoDosArtigos.aprovar();

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos);

        assertThat(sequencia.etapaAtual()).isEqualTo(introducao.getId());
    }

    /** Corrigir o que o professor apontou vem antes de seguir em frente. */
    @Test
    void aEtapaAtualVoltaParaAQuePrecisaDeRevisaoMesmoComAsSeguintesEnviadas() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);
        progressoDosArtigos.solicitarRevisao();
        ProgressoEtapa progressoDaIntroducao = enviada(introducao);

        SequenciaDeEtapas sequencia = sequenciaCom(progressoDosArtigos, progressoDaIntroducao);

        assertThat(sequencia.etapaAtual()).isEqualTo(artigos.getId());
    }

    @Test
    void naoHaEtapaAtualQuandoTodasForamAprovadas() {
        SequenciaDeEtapas sequencia = sequenciaCom(aprovada(artigos), aprovada(introducao), aprovada(fundamentacao));

        assertThat(sequencia.etapaAtual()).isNull();
    }

    @Test
    void naoHaEtapaAtualNumaFaseSemEtapaCadastrada() {
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(List.of(), List.of());

        assertThat(sequencia.etapaAtual()).isNull();
    }

    @Test
    void oEstadoDeUmaEtapaSemProgressoENaoIniciada() {
        SequenciaDeEtapas sequencia = sequenciaCom();

        assertThat(sequencia.estadoDe(artigos.getId())).isEqualTo(EstadoProgressoEtapa.NAO_INICIADA);
    }

    @Test
    void aFaseSoEstaConcluidaComTodasAsObrigatoriasAprovadas() {
        SequenciaDeEtapas faltandoUma = sequenciaCom(aprovada(artigos), aprovada(introducao));
        SequenciaDeEtapas completa = sequenciaCom(aprovada(artigos), aprovada(introducao), aprovada(fundamentacao));

        assertThat(faltandoUma.todasAsObrigatoriasAprovadas()).isFalse();
        assertThat(completa.todasAsObrigatoriasAprovadas()).isTrue();
    }

    @Test
    void umaFaseSemEtapaCadastradaNaoContaComoConcluida() {
        SequenciaDeEtapas vazia = SequenciaDeEtapas.de(List.of(), List.of());

        assertThat(vazia.todasAsObrigatoriasAprovadas()).isFalse();
        assertThat(vazia.todasAsObrigatoriasJaAprovadas()).isFalse();
    }

    /**
     * O caso que separa os dois metodos, e a razao de existirem os dois: o aluno reabre
     * uma etapa ja aprovada (regra 3). A fase deixa de estar completa AGORA — por isso
     * some o rotulo CONCLUIDA — mas ela JA esteve completa, e e isso que mantem a fase
     * seguinte aberta (RF12).
     */
    @Test
    void reabrirUmaEtapaAprovadaDesfazAConclusaoMasNaoOHistoricoDeAprovacao() {
        ProgressoEtapa progressoDosArtigos = aprovada(artigos);
        progressoDosArtigos.registrarEnvio();

        SequenciaDeEtapas sequencia =
                sequenciaCom(progressoDosArtigos, aprovada(introducao), aprovada(fundamentacao));

        assertThat(progressoDosArtigos.getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
        assertThat(sequencia.todasAsObrigatoriasAprovadas()).isFalse();
        assertThat(sequencia.todasAsObrigatoriasJaAprovadas()).isTrue();
    }

    @Test
    void etapaQueNuncaFoiAprovadaNaoContaComoJaAprovada() {
        SequenciaDeEtapas emRevisao = sequenciaCom(aprovada(artigos), aprovada(introducao), enviada(fundamentacao));

        assertThat(emRevisao.todasAsObrigatoriasJaAprovadas()).isFalse();
    }

    /**
     * O percurso inteiro da Fase 2 (JC0024), na ordem em que o aluno o faz: cada
     * aprovacao libera a etapa seguinte e move a etapa atual, e so a aprovacao da ultima
     * fecha a fase. Os casos acima testam cada passo isolado; este garante que
     * eles encaixam um no outro.
     */
    @Test
    void umAlunoPercorreAFaseDeTresEtapasAteConcluir() {
        ProgressoEtapa progressoDosArtigos = enviada(artigos);
        SequenciaDeEtapas comOsArtigosEmAnalise = sequenciaCom(progressoDosArtigos);
        assertThat(comOsArtigosEmAnalise.liberada(introducao.getId())).isFalse();

        progressoDosArtigos.aprovar();
        SequenciaDeEtapas depoisDosArtigos = sequenciaCom(progressoDosArtigos);
        assertThat(depoisDosArtigos.liberada(introducao.getId())).isTrue();
        assertThat(depoisDosArtigos.liberada(fundamentacao.getId())).isFalse();

        ProgressoEtapa progressoDaIntroducao = enviada(introducao);
        SequenciaDeEtapas comAIntroducaoEmAnalise = sequenciaCom(progressoDosArtigos, progressoDaIntroducao);
        assertThat(comAIntroducaoEmAnalise.liberada(fundamentacao.getId())).isFalse();
        assertThat(comAIntroducaoEmAnalise.etapaAtual()).isEqualTo(introducao.getId());

        progressoDaIntroducao.aprovar();
        SequenciaDeEtapas depoisDaIntroducao = sequenciaCom(progressoDosArtigos, progressoDaIntroducao);
        assertThat(depoisDaIntroducao.liberada(fundamentacao.getId())).isTrue();

        ProgressoEtapa progressoDaFundamentacao = enviada(fundamentacao);
        SequenciaDeEtapas comAUltimaEmAnalise =
                sequenciaCom(progressoDosArtigos, progressoDaIntroducao, progressoDaFundamentacao);
        assertThat(comAUltimaEmAnalise.etapaAtual()).isEqualTo(fundamentacao.getId());
        assertThat(comAUltimaEmAnalise.todasAsObrigatoriasAprovadas()).isFalse();

        progressoDaFundamentacao.aprovar();
        SequenciaDeEtapas concluida =
                sequenciaCom(progressoDosArtigos, progressoDaIntroducao, progressoDaFundamentacao);
        assertThat(concluida.etapaAtual()).isNull();
        assertThat(concluida.todasAsObrigatoriasAprovadas()).isTrue();
        assertThat(concluida.todasAsObrigatoriasJaAprovadas()).isTrue();
    }

    @Test
    void perguntarPorEtapaDeOutraFaseEErroDeProgramacao() {
        SequenciaDeEtapas sequencia = sequenciaCom();
        UUID etapaDeOutraFase = UUID.randomUUID();

        assertThatThrownBy(() -> sequencia.liberada(etapaDeOutraFase))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private SequenciaDeEtapas sequenciaCom(ProgressoEtapa... progressos) {
        return SequenciaDeEtapas.de(List.of(artigos, introducao, fundamentacao), List.of(progressos));
    }

    private Etapa criarEtapa(int ordem, String nome) {
        return new Etapa(faseId, ordem, nome, "Enunciado da etapa.", null, TipoProducao.TEXTO_RICO, 10, 200, 20);
    }

    private ProgressoEtapa enviada(Etapa etapa) {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapa.getId());
        progresso.registrarEnvio();
        return progresso;
    }

    private ProgressoEtapa aprovada(Etapa etapa) {
        ProgressoEtapa progresso = enviada(etapa);
        progresso.aprovar();
        return progresso;
    }
}
