package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioConquistadoDTO;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDaFaseDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioConcedidoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** O que o aluno ve dos beneficios (RF13, RF77): so os proprios, e os ganhos primeiro. */
class BeneficiosDoAlunoServiceTest {

    private final BeneficioRepository beneficioRepository = mock(BeneficioRepository.class);
    private final BeneficioConcedidoRepository concedidoRepository = mock(BeneficioConcedidoRepository.class);
    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);
    private final ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final BeneficiosDoAlunoService service = new BeneficiosDoAlunoService(
            beneficioRepository, concedidoRepository, turmaFacade, arquivoFacade, identidadeFacade, jornadaFacade);

    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();
    private final UUID outraFaseId = UUID.randomUUID();

    private Beneficio ganho;
    private Beneficio disponivel;

    @BeforeEach
    void configurar() {
        ganho = new Beneficio(professorId, faseId, "Ponto extra", "Meio ponto.");
        disponivel = new Beneficio(professorId, faseId, "Orientação", "Trinta minutos.");
        when(beneficioRepository.findById(ganho.getId())).thenReturn(Optional.of(ganho));
        when(concedidoRepository.findByAlunoIdOrderByConcedidoEmAsc(alunoId))
                .thenReturn(List.of(new BeneficioConcedido(ganho.getId(), alunoId)));
        when(turmaFacade.professorDoAluno(alunoId)).thenReturn(Optional.of(professorId));
        when(beneficioRepository.findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(professorId, faseId))
                .thenReturn(List.of(ganho, disponivel));
    }

    @Test
    void conquistasListaOQueOAlunoGanhouAindaDisponivel() {
        List<BeneficioConquistadoDTO> conquistados = service.listarConquistados(alunoId);

        assertThat(conquistados).extracting(BeneficioConquistadoDTO::titulo).containsExactly("Ponto extra");
        assertThat(conquistados.get(0).utilizadoEm()).isNull();
    }

    /** O ja ganho aparece uma vez so, marcado, e antes dos que ainda da para ganhar. */
    @Test
    void naFaseOsGanhosVemPrimeiroESemRepetir() {
        List<BeneficioDaFaseDTO> daFase = service.listarDaFase(alunoId, faseId);

        assertThat(daFase).extracting(BeneficioDaFaseDTO::titulo).containsExactly("Ponto extra", "Orientação");
        assertThat(daFase).extracting(BeneficioDaFaseDTO::conquistado).containsExactly(true, false);
    }

    @Test
    void oGanhoEmOutraFaseNaoApareceNestaFase() {
        List<BeneficioDaFaseDTO> daOutraFase = service.listarDaFase(alunoId, outraFaseId);

        assertThat(daOutraFase).isEmpty();
    }

    /** Sem turma, o aluno ainda ve o que ja ganhou, mas nao ha professor para oferecer mais. */
    @Test
    void semTurmaMostraSoOQueJaGanhou() {
        when(turmaFacade.professorDoAluno(alunoId)).thenReturn(Optional.empty());

        List<BeneficioDaFaseDTO> daFase = service.listarDaFase(alunoId, faseId);

        assertThat(daFase).extracting(BeneficioDaFaseDTO::titulo).containsExactly("Ponto extra");
    }

    // --- link de resgate pelo WhatsApp (RF84) ---

    private void prepararNomesEFase() {
        when(identidadeFacade.obterUsuario(professorId)).thenReturn(Optional.of(
                new UsuarioDTO(professorId, "Maria Silva", "maria@ufpr.br", "PROFESSOR")));
        when(identidadeFacade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Ana Souza", "ana@ufpr.br", "ALUNO")));
        when(jornadaFacade.obterResumoDaFase(faseId)).thenReturn(Optional.of(
                new FaseResumoDTO(faseId, 2, "Especialista em Introdução e Fundamentação Teórica")));
    }

    @Test
    void comAOpcaoEOTelefoneOBeneficioGanhoTrazOLink() {
        ganho.ligarResgatePorWhatsapp();
        when(identidadeFacade.obterTelefoneWhatsapp(professorId)).thenReturn(Optional.of("5541999998888"));
        prepararNomesEFase();

        BeneficioConquistadoDTO dto = service.listarConquistados(alunoId).get(0);

        assertThat(dto.resgatePorWhatsapp()).isTrue();
        assertThat(dto.linkWhatsapp()).startsWith("https://wa.me/5541999998888?text=");
        assertThat(dto.linkWhatsapp()).contains("Maria%20Silva").contains("Ana%20Souza").contains("Fase%202");
    }

    /** O criterio de teste da issue: beneficio sem a opcao nao traz link. */
    @Test
    void semAOpcaoNaoTrazLink() {
        when(identidadeFacade.obterTelefoneWhatsapp(professorId)).thenReturn(Optional.of("5541999998888"));

        BeneficioConquistadoDTO dto = service.listarConquistados(alunoId).get(0);

        assertThat(dto.resgatePorWhatsapp()).isFalse();
        assertThat(dto.linkWhatsapp()).isNull();
    }

    /** O criterio de teste da issue: professor sem telefone, sem link (a tela mostra a frase). */
    @Test
    void opcaoLigadaMasProfessorSemTelefoneNaoTrazLink() {
        ganho.ligarResgatePorWhatsapp();
        when(identidadeFacade.obterTelefoneWhatsapp(professorId)).thenReturn(Optional.empty());

        BeneficioConquistadoDTO dto = service.listarConquistados(alunoId).get(0);

        assertThat(dto.resgatePorWhatsapp()).isTrue();
        assertThat(dto.linkWhatsapp()).isNull();
    }

    /**
     * O criterio de teste da issue: quem nao ganhou nao recebe o link. A introducao da
     * fase lista tambem o que o aluno ainda nao ganhou, e o DTO dela nem tem o campo.
     */
    @Test
    void aIntroducaoDaFaseNaoTemLink() {
        ganho.ligarResgatePorWhatsapp();
        disponivel.ligarResgatePorWhatsapp();

        assertThat(BeneficioDaFaseDTO.class.getRecordComponents())
                .extracting(java.lang.reflect.RecordComponent::getName)
                .doesNotContain("linkWhatsapp");
    }
}
