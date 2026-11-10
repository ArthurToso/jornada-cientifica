package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.PosicaoDaFraseDTO;
import br.ufpr.jornadacientifica.gamificacao.api.TrechoDaFraseDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.TrechoDaFrase;
import br.ufpr.jornadacientifica.gamificacao.infra.CreditoXpRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.TrechoDaFraseRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Frase da jornada (RF89, ADR-016): cadastro pelo professor e o que o aluno ve. */
class FraseDaJornadaServiceTest {

    private final TrechoDaFraseRepository trechoRepository = mock(TrechoDaFraseRepository.class);
    private final CreditoXpRepository creditoXpRepository = mock(CreditoXpRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final FraseDaJornadaService service =
            new FraseDaJornadaService(trechoRepository, creditoXpRepository, jornadaFacade);

    private final UUID alunoId = UUID.randomUUID();
    private final UUID jornadaId = UUID.randomUUID();
    private final FaseResumoDTO fase1 = new FaseResumoDTO(UUID.randomUUID(), 1, "Aprendiz de Título");
    private final FaseResumoDTO fase2 = new FaseResumoDTO(UUID.randomUUID(), 2, "Especialista");
    private final FaseResumoDTO fase3 = new FaseResumoDTO(UUID.randomUUID(), 3, "Arquiteto de Metodologia");

    @BeforeEach
    void configurar() {
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1, fase2, fase3));
        when(jornadaFacade.obterOuIniciarJornada(alunoId)).thenReturn(new JornadaDTO(jornadaId, alunoId, Instant.now()));
        when(jornadaFacade.obterResumoDaFase(fase1.id())).thenReturn(Optional.of(fase1));
        when(trechoRepository.findByFaseId(any())).thenReturn(Optional.empty());
    }

    private void comTrecho(FaseResumoDTO fase, String texto) {
        when(trechoRepository.findByFaseId(fase.id())).thenReturn(Optional.of(new TrechoDaFrase(fase.id(), texto)));
    }

    private void conquistada(FaseResumoDTO fase) {
        when(creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, OrigemDoXp.FASE, fase.id()))
                .thenReturn(true);
    }

    // --- o que o aluno ve ------------------------------------------------------

    @Test
    void alunoVeOTextoSoDasFasesQueConcluiu() {
        comTrecho(fase1, "Grandes");
        comTrecho(fase2, "ideias");
        conquistada(fase1);

        List<PosicaoDaFraseDTO> frase = service.obterDoAluno(alunoId);

        assertThat(frase).extracting(PosicaoDaFraseDTO::faseOrdem).containsExactly(1, 2, 3);
        assertThat(frase).extracting(PosicaoDaFraseDTO::conquistada).containsExactly(true, false, false);
        // "ideias" existe, mas a fase 2 nao foi concluida: a resposta nao entrega o que falta.
        assertThat(frase).extracting(PosicaoDaFraseDTO::texto).containsExactly("Grandes", null, null);
    }

    @Test
    void faseConcluidaSemTrechoVemConquistadaESemTexto() {
        conquistada(fase1);

        List<PosicaoDaFraseDTO> frase = service.obterDoAluno(alunoId);

        assertThat(frase.get(0).conquistada()).isTrue();
        assertThat(frase.get(0).texto()).isNull();
    }

    /**
     * Regra 3 do CLAUDE.md: o aluno reabriu uma etapa aprovada da Fase 1 e ela voltou para
     * EM_ANALISE. A fase deixou de estar concluida AGORA, mas o credito de XP da fase nao e
     * apagado — e o trecho continua com o aluno, como o XP.
     *
     * O verifyNoMoreInteractions prova que o service nao consulta o estado atual das
     * etapas: ele so olha o credito, que e o que garante a regra.
     */
    @Test
    void etapaReabertaNaoTiraOTrechoJaGanho() {
        comTrecho(fase1, "Grandes");
        conquistada(fase1);

        List<PosicaoDaFraseDTO> frase = service.obterDoAluno(alunoId);

        assertThat(frase.get(0).conquistada()).isTrue();
        assertThat(frase.get(0).texto()).isEqualTo("Grandes");
        verify(jornadaFacade).obterOuIniciarJornada(alunoId);
        verify(jornadaFacade).listarResumosDasFases();
        verifyNoMoreInteractions(jornadaFacade);
    }

    /** O professor trocou o trecho depois que o aluno ganhou: o aluno ve o texto atual. */
    @Test
    void alunoVeSempreOTextoAtual() {
        TrechoDaFrase trecho = new TrechoDaFrase(fase1.id(), "Grandes");
        when(trechoRepository.findByFaseId(fase1.id())).thenReturn(Optional.of(trecho));
        conquistada(fase1);

        trecho.trocarTexto("Enormes");
        List<PosicaoDaFraseDTO> frase = service.obterDoAluno(alunoId);

        assertThat(frase.get(0).texto()).isEqualTo("Enormes");
    }

    // --- cadastro pelo professor -----------------------------------------------

    @Test
    void professorVeTodasAsFasesComOuSemTrecho() {
        comTrecho(fase2, "ideias");

        List<TrechoDaFraseDTO> fases = service.listarParaProfessor();

        assertThat(fases).extracting(TrechoDaFraseDTO::faseOrdem).containsExactly(1, 2, 3);
        assertThat(fases).extracting(TrechoDaFraseDTO::texto).containsExactly(null, "ideias", null);
    }

    @Test
    void salvarCriaOTrechoQuandoAFaseNaoTem() {
        TrechoDaFraseDTO salvo = service.salvar(fase1.id(), " Grandes ");

        assertThat(salvo.texto()).isEqualTo("Grandes");
        assertThat(salvo.faseNome()).isEqualTo("Aprendiz de Título");
        verify(trechoRepository).saveAndFlush(any(TrechoDaFrase.class));
    }

    @Test
    void salvarTrocaOTextoQuandoAFaseJaTem() {
        TrechoDaFrase existente = new TrechoDaFrase(fase1.id(), "Grandes");
        when(trechoRepository.findByFaseId(fase1.id())).thenReturn(Optional.of(existente));

        TrechoDaFraseDTO salvo = service.salvar(fase1.id(), "Enormes");

        assertThat(salvo.texto()).isEqualTo("Enormes");
        assertThat(existente.getTexto()).isEqualTo("Enormes");
        verify(trechoRepository, never()).saveAndFlush(any());
    }

    @Test
    void salvarEmFaseQueNaoExisteE404() {
        UUID inexistente = UUID.randomUUID();
        when(jornadaFacade.obterResumoDaFase(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.salvar(inexistente, "Grandes"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    /** Dois professores criando o trecho da mesma fase ao mesmo tempo: o segundo recebe 409. */
    @Test
    void corridaNaCriacaoViraConflito() {
        when(trechoRepository.saveAndFlush(any(TrechoDaFrase.class)))
                .thenThrow(new DataIntegrityViolationException("uk_gam_trecho_da_frase_fase"));

        assertThatThrownBy(() -> service.salvar(fase1.id(), "Grandes"))
                .isInstanceOf(ConflitoDeEstadoException.class);
    }

    @Test
    void removerApagaOTrechoDaFase() {
        TrechoDaFrase existente = new TrechoDaFrase(fase1.id(), "Grandes");
        when(trechoRepository.findByFaseId(fase1.id())).thenReturn(Optional.of(existente));

        service.remover(fase1.id());

        verify(trechoRepository).delete(existente);
    }

    @Test
    void removerDeFaseSemTrechoNaoFazNada() {
        service.remover(fase1.id());

        verify(trechoRepository, never()).delete(any());
    }
}
