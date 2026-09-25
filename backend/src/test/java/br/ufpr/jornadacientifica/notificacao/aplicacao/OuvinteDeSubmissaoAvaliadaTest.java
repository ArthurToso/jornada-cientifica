package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAvaliadaEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * O aviso que o aluno recebe de cada avaliacao (RF29): um texto para aprovada, outro para
 * revisao, o link para a etapa avaliada, e sem duplicata quando o evento se repete.
 *
 * Teste sem Spring: chama o metodo do ouvinte direto, com o service de verdade sobre um
 * repositorio mockado. A parte "roda depois do commit" e do framework e nao se testa aqui.
 */
class OuvinteDeSubmissaoAvaliadaTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final OuvinteDeSubmissaoAvaliada ouvinte =
            new OuvinteDeSubmissaoAvaliada(new NotificacaoService(repository));

    private final UUID alunoId = UUID.randomUUID();
    private final UUID submissaoId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    @Test
    void avaliacaoAprovadaGeraOAvisoDeAprovacao() {
        ouvinte.aoAvaliarSubmissao(evento("APROVADO"));

        Notificacao aviso = avisoGravado();
        assertThat(aviso.getDestinatarioId()).isEqualTo(alunoId);
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.AVALIACAO_APROVADA);
        assertThat(aviso.getTitulo()).isEqualTo("Entrega aprovada: Introdução");
        assertThat(aviso.getTexto()).isEqualTo("O professor aprovou sua entrega. Veja o parecer.");
        assertThat(aviso.getOrigemId()).isEqualTo(submissaoId);
    }

    /** RNF03: o aviso de revisao diz o que fazer, e e diferente do de aprovacao. */
    @Test
    void revisaoPedidaGeraOutroAvisoOrientadoAAcao() {
        ouvinte.aoAvaliarSubmissao(evento("REVISAO_NECESSARIA"));

        Notificacao aviso = avisoGravado();
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.AVALIACAO_REVISAO);
        assertThat(aviso.getTitulo()).isEqualTo("Revisão pedida: Introdução");
        assertThat(aviso.getTexto()).isEqualTo("O professor pediu ajustes. Leia o parecer e envie uma nova versão.");
    }

    @Test
    void oLinkAbreOResultadoDaEtapaAvaliada() {
        ouvinte.aoAvaliarSubmissao(evento("APROVADO"));

        assertThat(avisoGravado().getLink()).isEqualTo("/aluno/fases/" + faseId + "/etapas/" + etapaId + "/resultado");
    }

    @Test
    void oMesmoEventoDeNovoNaoDuplicaOAviso() {
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.AVALIACAO_APROVADA, submissaoId))
                .thenReturn(false)
                .thenReturn(true);

        ouvinte.aoAvaliarSubmissao(evento("APROVADO"));
        ouvinte.aoAvaliarSubmissao(evento("APROVADO"));

        verify(repository, times(1)).save(any(Notificacao.class));
    }

    /** Cada versao avaliada e uma origem diferente: revisao da v1 e aprovacao da v2 geram dois avisos. */
    @Test
    void avisoDeRevisaoNaoImpedeOAvisoDeAprovacaoDeOutraVersao() {
        UUID segundaVersao = UUID.randomUUID();

        ouvinte.aoAvaliarSubmissao(evento("REVISAO_NECESSARIA"));
        ouvinte.aoAvaliarSubmissao(new SubmissaoAvaliadaEvent(
                segundaVersao, alunoId, etapaId, "Introdução", faseId, "APROVADO", Instant.now()));

        verify(repository, times(2)).save(any(Notificacao.class));
    }

    private SubmissaoAvaliadaEvent evento(String decisao) {
        return new SubmissaoAvaliadaEvent(submissaoId, alunoId, etapaId, "Introdução", faseId, decisao, Instant.now());
    }

    private Notificacao avisoGravado() {
        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(repository).save(captor.capture());
        return captor.getValue();
    }
}
