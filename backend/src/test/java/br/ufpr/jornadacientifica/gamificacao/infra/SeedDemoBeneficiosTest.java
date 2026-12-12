package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficioService;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDTO;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Beneficios padrao da Fase 1 na demonstracao: os dois que o professor orientador
 * cadastrou, criados uma vez so, com o WhatsApp ligado so se houver telefone.
 */
class SeedDemoBeneficiosTest {

    private final BeneficioService beneficioService = mock(BeneficioService.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);

    private final SeedDemoBeneficios seed =
            new SeedDemoBeneficios(beneficioService, jornadaFacade, identidadeFacade);

    private final UUID fase1Id = UUID.randomUUID();
    private final UUID fase2Id = UUID.randomUUID();
    private final UUID professoraId = UUID.randomUUID();
    private final UUID beneficioCriadoId = UUID.randomUUID();

    @BeforeEach
    void prepararFasesEProfessora() {
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(
                new FaseResumoDTO(fase1Id, 1, "Aprendiz de Título"),
                new FaseResumoDTO(fase2Id, 2, "Especialista")));
        UsuarioDTO professora = new UsuarioDTO(professoraId, "Prof um", "profa@ufpr.br", "PROFESSOR");
        when(identidadeFacade.obterUsuarioPorEmail("profa@ufpr.br")).thenReturn(Optional.of(professora));
        when(beneficioService.criar(eq(professoraId), eq(fase1Id), anyString(), anyString()))
                .thenReturn(beneficio(beneficioCriadoId, fase1Id));
    }

    @Test
    void deveCriarOsDoisBeneficiosDoProfessorNaFase1() {
        when(beneficioService.listarDoProfessor(professoraId)).thenReturn(List.of());

        seed.run(new DefaultApplicationArguments());

        verify(beneficioService).criar(eq(professoraId), eq(fase1Id),
                eq("Orientação de 10 minutos com o Professor"), anyString());
        verify(beneficioService).criar(eq(professoraId), eq(fase1Id),
                eq("Liberação de um artigo científico para entender a próxima etapa"), anyString());
    }

    @Test
    void naoDeveDuplicarQuandoAProfessoraJaTemBeneficioNaFase1() {
        when(beneficioService.listarDoProfessor(professoraId))
                .thenReturn(List.of(beneficio(UUID.randomUUID(), fase1Id)));

        seed.run(new DefaultApplicationArguments());

        verify(beneficioService, never()).criar(any(UUID.class), any(UUID.class), anyString(), anyString());
    }

    @Test
    void beneficioEmOutraFaseNaoImpedeOsDaFase1() {
        when(beneficioService.listarDoProfessor(professoraId))
                .thenReturn(List.of(beneficio(UUID.randomUUID(), fase2Id)));

        seed.run(new DefaultApplicationArguments());

        verify(beneficioService, times(2))
                .criar(eq(professoraId), eq(fase1Id), anyString(), anyString());
    }

    @Test
    void deveLigarOWhatsappDaOrientacaoQuandoAProfessoraTemTelefone() {
        when(beneficioService.listarDoProfessor(professoraId)).thenReturn(List.of());
        when(identidadeFacade.obterTelefoneWhatsapp(professoraId)).thenReturn(Optional.of("5541999999999"));

        seed.run(new DefaultApplicationArguments());

        verify(beneficioService).ligarResgatePorWhatsapp(beneficioCriadoId, professoraId);
    }

    @Test
    void naoDeveLigarOWhatsappSemTelefone() {
        when(beneficioService.listarDoProfessor(professoraId)).thenReturn(List.of());
        when(identidadeFacade.obterTelefoneWhatsapp(professoraId)).thenReturn(Optional.empty());

        seed.run(new DefaultApplicationArguments());

        verify(beneficioService, never()).ligarResgatePorWhatsapp(any(UUID.class), any(UUID.class));
    }

    private BeneficioDTO beneficio(UUID id, UUID faseId) {
        return new BeneficioDTO(id, faseId, "Título", "Descrição", null, true, Instant.now(), 0, false);
    }
}
