package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Regra 6 no cadastro de beneficios: cada professor so mexe nos proprios (RF76). */
class BeneficioServiceTest {

    private final BeneficioRepository repository = mock(BeneficioRepository.class);
    private final BeneficioConcedidoRepository concedidoRepository = mock(BeneficioConcedidoRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final BeneficioService service = new BeneficioService(repository, concedidoRepository, jornadaFacade, arquivoFacade, identidadeFacade);

    private final UUID professorId = UUID.randomUUID();
    private final UUID outroProfessorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();

    private Beneficio beneficio;

    @BeforeEach
    void configurar() {
        when(jornadaFacade.existeFase(faseId)).thenReturn(true);
        beneficio = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto na nota final.");
        when(repository.findById(beneficio.getId())).thenReturn(Optional.of(beneficio));
    }

    @Test
    void criaAtivoNaFaseEscolhida() {
        BeneficioDTO criado = service.criar(professorId, faseId, "Orientação", "Trinta minutos.");

        assertThat(criado.ativo()).isTrue();
        assertThat(criado.faseId()).isEqualTo(faseId);
        assertThat(criado.anexo()).isNull();
        verify(repository).save(any(Beneficio.class));
    }

    @Test
    void recusaFaseQueNaoExiste() {
        UUID faseInexistente = UUID.randomUUID();
        when(jornadaFacade.existeFase(faseInexistente)).thenReturn(false);

        assertThatThrownBy(() -> service.criar(professorId, faseInexistente, "Título", "Descrição."))
                .isInstanceOf(BeneficioInvalidoException.class);
        verify(repository, never()).save(any(Beneficio.class));
    }

    /** Regra 6: trocar o UUID da URL nao da acesso ao beneficio de outro professor. */
    @Test
    void professorNaoEditaBeneficioDeOutro() {
        assertThatThrownBy(() -> service.editar(beneficio.getId(), outroProfessorId, faseId, "X", "Y"))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(beneficio.getTitulo()).isEqualTo("Ponto extra");
    }

    @Test
    void professorNaoDesativaNemApagaBeneficioDeOutro() {
        assertThatThrownBy(() -> service.desativar(beneficio.getId(), outroProfessorId))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.excluir(beneficio.getId(), outroProfessorId))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(beneficio.isAtivo()).isTrue();
        verify(repository, never()).delete(any(Beneficio.class));
    }

    @Test
    void beneficioQueNaoExisteDa404() {
        UUID inexistente = UUID.randomUUID();
        when(repository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.desativar(inexistente, professorId))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void desativaEReativa() {
        assertThat(service.desativar(beneficio.getId(), professorId).ativo()).isFalse();
        assertThat(service.reativar(beneficio.getId(), professorId).ativo()).isTrue();
    }

    /** Trocar o anexo apaga o anterior do modulo arquivo: um beneficio tem um anexo so. */
    @Test
    void trocarOAnexoApagaOAnterior() {
        UUID anterior = UUID.randomUUID();
        beneficio.trocarAnexo(anterior);
        MockMultipartFile pdf = new MockMultipartFile("anexo", "regras.pdf", "application/pdf", new byte[] {1});
        ArquivoDTO guardado = arquivo(UUID.randomUUID());
        when(arquivoFacade.armazenarAnexoDeBeneficio(pdf, professorId)).thenReturn(guardado);
        when(arquivoFacade.obterMetadado(guardado.id())).thenReturn(Optional.of(guardado));

        BeneficioDTO resultado = service.anexar(beneficio.getId(), professorId, pdf);

        assertThat(resultado.anexo().id()).isEqualTo(guardado.id());
        verify(arquivoFacade).remover(anterior);
    }

    @Test
    void recusaAnexoQueNaoEPdfNemImagem() {
        MockMultipartFile planilha = new MockMultipartFile("anexo", "notas.xlsx", "application/vnd.ms-excel", new byte[] {1});

        assertThatThrownBy(() -> service.anexar(beneficio.getId(), professorId, planilha))
                .isInstanceOf(BeneficioInvalidoException.class);
        verify(arquivoFacade, never()).armazenarAnexoDeBeneficio(any(), any());
    }

    @Test
    void excluirApagaTambemOAnexo() {
        UUID anexo = UUID.randomUUID();
        beneficio.trocarAnexo(anexo);

        service.excluir(beneficio.getId(), professorId);

        verify(repository).delete(beneficio);
        verify(arquivoFacade).remover(anexo);
    }

    // --- beneficio ja concedido (JC0081, ADR-009 secao 5) ------------------

    /** O aluno precisa continuar vendo exatamente o que ganhou: editar e apagar dao 409. */
    @Test
    void beneficioConcedidoNaoPodeSerEditadoNemApagado() {
        when(concedidoRepository.countByBeneficioId(beneficio.getId())).thenReturn(2L);

        assertThatThrownBy(() -> service.editar(beneficio.getId(), professorId, faseId, "Outro", "Outra"))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasMessageContaining("Desative");
        assertThatThrownBy(() -> service.excluir(beneficio.getId(), professorId))
                .isInstanceOf(ConflitoDeEstadoException.class);
        assertThat(beneficio.getTitulo()).isEqualTo("Ponto extra");
        verify(repository, never()).delete(any(Beneficio.class));
    }

    /** Trocar ou tirar o anexo tambem mudaria o que o aluno recebeu. */
    @Test
    void beneficioConcedidoNaoTrocaNemPerdeOAnexo() {
        when(concedidoRepository.countByBeneficioId(beneficio.getId())).thenReturn(1L);
        MockMultipartFile pdf = new MockMultipartFile("anexo", "regras.pdf", "application/pdf", new byte[] {1});

        assertThatThrownBy(() -> service.anexar(beneficio.getId(), professorId, pdf))
                .isInstanceOf(ConflitoDeEstadoException.class);
        assertThatThrownBy(() -> service.removerAnexo(beneficio.getId(), professorId))
                .isInstanceOf(ConflitoDeEstadoException.class);
    }

    @Test
    void beneficioConcedidoContinuaPodendoSerDesativado() {
        when(concedidoRepository.countByBeneficioId(beneficio.getId())).thenReturn(3L);

        BeneficioDTO desativado = service.desativar(beneficio.getId(), professorId);

        assertThat(desativado.ativo()).isFalse();
        assertThat(desativado.quantidadeDeConcessoes()).isEqualTo(3L);
    }

    private ArquivoDTO arquivo(UUID id) {
        return new ArquivoDTO(id, "regras.pdf", "application/pdf", 1L, professorId);
    }

    // --- resgate pelo WhatsApp (RF84) ---

    @Test
    void ligarResgateSemTelefoneDa400() {
        when(identidadeFacade.obterTelefoneWhatsapp(professorId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ligarResgatePorWhatsapp(beneficio.getId(), professorId))
                .isInstanceOf(BeneficioInvalidoException.class)
                .hasMessageContaining("Configuracoes");
        assertThat(beneficio.isResgatePorWhatsapp()).isFalse();
    }

    /** Pode ligar mesmo depois de conceder: muda so como o aluno combina o resgate. */
    @Test
    void ligaEDesligaMesmoComBeneficioJaConcedido() {
        when(identidadeFacade.obterTelefoneWhatsapp(professorId)).thenReturn(Optional.of("5541999998888"));
        when(concedidoRepository.countByBeneficioId(beneficio.getId())).thenReturn(3L);

        assertThat(service.ligarResgatePorWhatsapp(beneficio.getId(), professorId).resgatePorWhatsapp()).isTrue();
        assertThat(service.desligarResgatePorWhatsapp(beneficio.getId(), professorId).resgatePorWhatsapp()).isFalse();
    }

    @Test
    void professorNaoLigaResgateDeBeneficioDeOutro() {
        assertThatThrownBy(() -> service.ligarResgatePorWhatsapp(beneficio.getId(), outroProfessorId))
                .isInstanceOf(AccessDeniedException.class);
    }
}
