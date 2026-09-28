package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.ConcessaoDoBeneficioDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.AcaoDeUso;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.dominio.RegistroDeUso;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.RegistroDeUsoRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Marcar e desfazer o uso de um beneficio (RF78), com as duas conferencias da regra 6. */
class UsoDeBeneficioServiceTest {

    private final BeneficioRepository beneficioRepository = mock(BeneficioRepository.class);
    private final BeneficioConcedidoRepository concedidoRepository = mock(BeneficioConcedidoRepository.class);
    private final RegistroDeUsoRepository registroRepository = mock(RegistroDeUsoRepository.class);
    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final UsoDeBeneficioService service = new UsoDeBeneficioService(
            beneficioRepository, concedidoRepository, registroRepository, turmaFacade, identidadeFacade);

    private final UUID professorId = UUID.randomUUID();
    private final UUID outroProfessorId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    private Beneficio beneficio;
    private BeneficioConcedido concedido;

    @BeforeEach
    void configurar() {
        beneficio = new Beneficio(professorId, UUID.randomUUID(), "Ponto extra", "Meio ponto.");
        concedido = new BeneficioConcedido(beneficio.getId(), alunoId);
        when(beneficioRepository.findById(beneficio.getId())).thenReturn(Optional.of(beneficio));
        when(concedidoRepository.findById(concedido.getId())).thenReturn(Optional.of(concedido));
        when(turmaFacade.professorEnsinaAluno(professorId, alunoId)).thenReturn(true);
        when(identidadeFacade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Aluno Um", "aluno1@ufpr.br", "ALUNO")));
    }

    @Test
    void listaQuemRecebeuComONome() {
        when(concedidoRepository.findByBeneficioIdOrderByConcedidoEmAsc(beneficio.getId()))
                .thenReturn(List.of(concedido));

        List<ConcessaoDoBeneficioDTO> lista = service.listarConcessoes(beneficio.getId(), professorId);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).nomeDoAluno()).isEqualTo("Aluno Um");
        assertThat(lista.get(0).utilizadoEm()).isNull();
        assertThat(lista.get(0).podeMarcar()).isTrue();
    }

    /** O criterio de teste da issue: marcar e desfazer, com o historico gravado. */
    @Test
    void marcarEDesfazerFicamNoHistorico() {
        ConcessaoDoBeneficioDTO marcado = service.marcarComoUtilizado(beneficio.getId(), concedido.getId(), professorId);
        assertThat(marcado.utilizadoEm()).isNotNull();

        ConcessaoDoBeneficioDTO desfeito = service.desfazerUso(beneficio.getId(), concedido.getId(), professorId);
        assertThat(desfeito.utilizadoEm()).isNull();

        ArgumentCaptor<RegistroDeUso> captor = ArgumentCaptor.forClass(RegistroDeUso.class);
        verify(registroRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(RegistroDeUso::getAcao)
                .containsExactly(AcaoDeUso.MARCADO, AcaoDeUso.DESFEITO);
        assertThat(captor.getAllValues()).extracting(RegistroDeUso::getProfessorId).containsOnly(professorId);
    }

    /** O criterio de teste da issue: professor de outra turma recebe 403. */
    @Test
    void professorQueNaoEDonoDoBeneficioRecebe403() {
        assertThatThrownBy(() -> service.marcarComoUtilizado(beneficio.getId(), concedido.getId(), outroProfessorId))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(concedido.estaUtilizado()).isFalse();
    }

    /** Dono do beneficio, mas o aluno ja nao e dele: quem aplica e o professor atual. */
    @Test
    void professorQueNaoEnsinaMaisOAlunoRecebe403() {
        when(turmaFacade.professorEnsinaAluno(professorId, alunoId)).thenReturn(false);

        assertThatThrownBy(() -> service.marcarComoUtilizado(beneficio.getId(), concedido.getId(), professorId))
                .isInstanceOf(AccessDeniedException.class);
        verify(registroRepository, never()).save(any(RegistroDeUso.class));
    }

    @Test
    void marcarDuasVezesDa409() {
        service.marcarComoUtilizado(beneficio.getId(), concedido.getId(), professorId);

        assertThatThrownBy(() -> service.marcarComoUtilizado(beneficio.getId(), concedido.getId(), professorId))
                .isInstanceOf(ConflitoDeEstadoException.class);
    }

    @Test
    void desfazerOQueNaoFoiMarcadoDa409() {
        assertThatThrownBy(() -> service.desfazerUso(beneficio.getId(), concedido.getId(), professorId))
                .isInstanceOf(ConflitoDeEstadoException.class);
    }

    /** A concessao tem de ser daquele beneficio: trocar um id na URL nao mistura as duas. */
    @Test
    void concessaoDeOutroBeneficioDa404() {
        BeneficioConcedido deOutro = new BeneficioConcedido(UUID.randomUUID(), alunoId);
        when(concedidoRepository.findById(deOutro.getId())).thenReturn(Optional.of(deOutro));

        assertThatThrownBy(() -> service.marcarComoUtilizado(beneficio.getId(), deOutro.getId(), professorId))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
