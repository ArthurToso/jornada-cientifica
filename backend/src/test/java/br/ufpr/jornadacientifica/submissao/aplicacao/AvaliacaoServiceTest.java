package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.submissao.api.AvaliacaoRealizadaDTO;
import br.ufpr.jornadacientifica.submissao.api.PendenteDeAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import br.ufpr.jornadacientifica.submissao.dominio.FormatoConteudo;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.FeedbackRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Cobre as duas abas da fila do professor e o filtro por turma que a regra 6 exige
 * nas duas rotas de leitura: a lista de pendentes e o detalhe de uma submissao.
 */
class AvaliacaoServiceTest {

    private final SubmissaoRepository submissaoRepository = mock(SubmissaoRepository.class);
    private final FeedbackRepository feedbackRepository = mock(FeedbackRepository.class);
    private final HistoricoSubmissaoService historicoSubmissaoService =
            mock(HistoricoSubmissaoService.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final VerificacaoVinculoProfessorAluno verificacaoVinculo =
            mock(VerificacaoVinculoProfessorAluno.class);

    private final AvaliacaoService avaliacaoService = new AvaliacaoService(
            submissaoRepository,
            feedbackRepository,
            historicoSubmissaoService,
            jornadaFacade,
            identidadeFacade,
            verificacaoVinculo);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();

    private Submissao versao1;
    private Submissao versao2;

    @BeforeEach
    void configurarCenario() {
        versao1 = Submissao.deTextoCurto(jornadaId, etapaId, 1, "Primeiro titulo", alunoId);
        versao2 = Submissao.deTextoCurto(jornadaId, etapaId, 2, "Segundo titulo", alunoId);

        when(submissaoRepository.findAllById(anyIterable())).thenReturn(List.of(versao1, versao2));
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(
                new EtapaDTO(etapaId, UUID.randomUUID(), "Titulo do Artigo", "TEXTO_CURTO", 10, 200, 20)));
        when(identidadeFacade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Aluno Um", "aluno@ufpr.br", "ALUNO")));
    }

    @Test
    void deveListarOsPareceresDoProfessorNaOrdemQueVeioDoRepositorio() {
        Feedback pedidoDeRevisao = new Feedback(versao1.getId(), professorId, Decisao.REVISAO_NECESSARIA, "Refine o escopo.");
        Feedback aprovacao = new Feedback(versao2.getId(), professorId, Decisao.APROVADO, "Ficou bom.");
        // O repositorio ja devolve do mais recente para o mais antigo.
        when(feedbackRepository.findByProfessorIdOrderByAvaliadoEmDesc(professorId))
                .thenReturn(List.of(aprovacao, pedidoDeRevisao));

        List<AvaliacaoRealizadaDTO> avaliadas = avaliacaoService.listarAvaliadasPor(professorId);

        assertThat(avaliadas).hasSize(2);
        assertThat(avaliadas.get(0).decisao()).isEqualTo("APROVADO");
        assertThat(avaliadas.get(0).numeroVersao()).isEqualTo(2);
        assertThat(avaliadas.get(0).alunoNome()).isEqualTo("Aluno Um");
        assertThat(avaliadas.get(0).etapaNome()).isEqualTo("Titulo do Artigo");
        assertThat(avaliadas.get(1).decisao()).isEqualTo("REVISAO_NECESSARIA");
        assertThat(avaliadas.get(1).comentario()).isEqualTo("Refine o escopo.");
    }

    // Sem parecer nenhum a tela nao pode quebrar, e nem faz sentido ir ao banco atras
    // de submissoes de uma lista vazia.
    @Test
    void deveDevolverListaVaziaQuandoOProfessorAindaNaoAvaliouNada() {
        when(feedbackRepository.findByProfessorIdOrderByAvaliadoEmDesc(professorId))
                .thenReturn(List.of());

        List<AvaliacaoRealizadaDTO> avaliadas = avaliacaoService.listarAvaliadasPor(professorId);

        assertThat(avaliadas).isEmpty();
        verify(submissaoRepository, never()).findAllById(anyIterable());
    }

    // Varios pareceres do mesmo aluno na mesma etapa nao podem virar uma ida por
    // parecer as Facades dos outros modulos.
    @Test
    void deveResolverNomeDeAlunoEDeEtapaUmaVezSoQuandoSeRepetem() {
        Feedback primeiro = new Feedback(versao1.getId(), professorId, Decisao.REVISAO_NECESSARIA, "Refine.");
        Feedback segundo = new Feedback(versao2.getId(), professorId, Decisao.APROVADO, "Ficou bom.");
        when(feedbackRepository.findByProfessorIdOrderByAvaliadoEmDesc(professorId))
                .thenReturn(List.of(segundo, primeiro));

        avaliacaoService.listarAvaliadasPor(professorId);

        verify(identidadeFacade).obterUsuario(alunoId);
        verify(jornadaFacade).obterEtapa(etapaId);
    }

    /**
     * Regra 6 na fila: a etapa em analise de um aluno de outro professor nao pode
     * aparecer. Sem este filtro, o nome do aluno e o titulo da etapa ja teriam
     * vazado antes de o clique morrer em 403.
     */
    @Test
    void filaDePendentesSoTrazAlunosDasTurmasDoProfessor() {
        UUID jornadaDeOutroAluno = UUID.randomUUID();
        UUID outroAlunoId = UUID.randomUUID();
        when(verificacaoVinculo.alunosQueEsteProfessorAvalia(professorId)).thenReturn(List.of(alunoId));
        when(jornadaFacade.listarEtapasEmAnalise()).thenReturn(List.of(
                new EtapaEmAnaliseDTO(jornadaId, alunoId, etapaId, "Titulo do Artigo", "Fase 1", Instant.now()),
                new EtapaEmAnaliseDTO(
                        jornadaDeOutroAluno, outroAlunoId, etapaId, "Titulo do Artigo", "Fase 1", Instant.now())));
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(versao2));

        List<PendenteDeAvaliacaoDTO> pendentes = avaliacaoService.listarPendentes(professorId);

        assertThat(pendentes).hasSize(1);
        assertThat(pendentes.get(0).submissaoId()).isEqualTo(versao2.getId());
        verify(submissaoRepository, never())
                .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaDeOutroAluno, etapaId);
    }

    /** Professor sem turma nenhuma nao tem fila — e nem vai ao banco atras dela. */
    @Test
    void professorSemAlunosRecebeFilaVazia() {
        when(verificacaoVinculo.alunosQueEsteProfessorAvalia(professorId)).thenReturn(List.of());

        assertThat(avaliacaoService.listarPendentes(professorId)).isEmpty();
        verify(jornadaFacade, never()).listarEtapasEmAnalise();
    }

    /**
     * Filtrar a fila nao basta: esta rota recebe o id da submissao na URL, entao um
     * professor chegaria ao trabalho de aluno de outra turma digitando o UUID.
     */
    @Test
    void detalheRecusaSubmissaoDeAlunoDeOutraTurma() {
        when(submissaoRepository.findById(versao2.getId())).thenReturn(Optional.of(versao2));
        when(verificacaoVinculo.professorPodeAvaliarAluno(professorId, alunoId)).thenReturn(false);

        assertThatThrownBy(() -> avaliacaoService.obterDetalhe(versao2.getId(), professorId))
                .isInstanceOf(AccessDeniedException.class);
    }
}
