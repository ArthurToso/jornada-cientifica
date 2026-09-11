package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * "Sem turma nao ha jornada". Como obterOuIniciarJornada e a porta de entrada de
 * quase tudo do lado do aluno, esta regra decide a resposta da trilha, do detalhe de
 * fase, dos POSTs de submissao e das conquistas de uma vez so.
 */
class JornadaServiceTest {

    private final JornadaRepository jornadaRepository = mock(JornadaRepository.class);
    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);

    private final JornadaService jornadaService = new JornadaService(jornadaRepository, turmaFacade);

    private final UUID alunoId = UUID.randomUUID();

    @Test
    void deveCriarJornadaNoPrimeiroAcessoDeAlunoComTurma() {
        when(turmaFacade.alunoTemTurmaAtiva(alunoId)).thenReturn(true);
        when(jornadaRepository.findByAlunoId(alunoId)).thenReturn(Optional.empty());
        when(jornadaRepository.save(any(Jornada.class))).thenAnswer(chamada -> chamada.getArgument(0));

        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);

        assertThat(jornada.alunoId()).isEqualTo(alunoId);
        verify(jornadaRepository).save(any(Jornada.class));
    }

    @Test
    void deveDevolverAJornadaQueJaExiste() {
        Jornada existente = new Jornada(alunoId);
        when(turmaFacade.alunoTemTurmaAtiva(alunoId)).thenReturn(true);
        when(jornadaRepository.findByAlunoId(alunoId)).thenReturn(Optional.of(existente));

        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);

        assertThat(jornada.id()).isEqualTo(existente.getId());
        verify(jornadaRepository, never()).save(any(Jornada.class));
    }

    @Test
    void alunoSemTurmaNaoGanhaJornada() {
        when(turmaFacade.alunoTemTurmaAtiva(alunoId)).thenReturn(false);

        assertThatThrownBy(() -> jornadaService.obterOuIniciarJornada(alunoId))
                .isInstanceOf(AlunoSemTurmaException.class)
                .hasMessageContaining("turma");

        verify(jornadaRepository, never()).save(any(Jornada.class));
    }

    /**
     * A checagem vale tambem para quem JA tinha jornada: desmatriculado perde o
     * acesso. A linha nao e apagada — rematricular devolve tudo.
     */
    @Test
    void alunoDesmatriculadoPerdeOAcessoAJornadaQueJaExistia() {
        when(turmaFacade.alunoTemTurmaAtiva(alunoId)).thenReturn(false);
        when(jornadaRepository.findByAlunoId(alunoId)).thenReturn(Optional.of(new Jornada(alunoId)));

        assertThatThrownBy(() -> jornadaService.obterOuIniciarJornada(alunoId))
                .isInstanceOf(AlunoSemTurmaException.class);
    }

    /**
     * O codigo e o que a tela usa para reconhecer ESTE 409 entre os outros e levar o
     * aluno para a pagina que explica o que fazer. A mensagem e texto para humanos e
     * pode ser reescrita; o codigo e contrato, e por isso tem teste.
     */
    @Test
    void o409DeSemTurmaViajaComOCodigoQueATelaReconhece() {
        when(turmaFacade.alunoTemTurmaAtiva(alunoId)).thenReturn(false);

        assertThatThrownBy(() -> jornadaService.obterOuIniciarJornada(alunoId))
                .isInstanceOf(AlunoSemTurmaException.class)
                .extracting(erro -> ((AlunoSemTurmaException) erro).getCodigo())
                .isEqualTo("ALUNO_SEM_TURMA");
    }
}
