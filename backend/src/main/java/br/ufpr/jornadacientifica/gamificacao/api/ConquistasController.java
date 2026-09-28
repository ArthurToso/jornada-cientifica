package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficiosDoAlunoService;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.ConquistasService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Visao do aluno sobre as proprias conquistas.
 *
 * Como em JornadaController, nenhum endpoint recebe alunoId ou jornadaId por
 * parametro: a jornada sai sempre do usuario autenticado no token, entao um aluno nao
 * consegue pedir as conquistas de outro — nao ha o que falsificar na requisicao.
 */
@RestController
@RequestMapping("/api/gamificacao")
public class ConquistasController {

    private final ConquistasService conquistasService;
    private final BeneficiosDoAlunoService beneficiosDoAlunoService;

    public ConquistasController(
            ConquistasService conquistasService, BeneficiosDoAlunoService beneficiosDoAlunoService) {
        this.conquistasService = conquistasService;
        this.beneficiosDoAlunoService = beneficiosDoAlunoService;
    }

    /**
     * O que o aluno ganha ao concluir a fase, e o que ele ja ganhou nela. RF13, RF77.
     *
     * O faseId vem da URL, mas o aluno vem do token: ele so ve os beneficios do proprio
     * professor e as proprias concessoes (regra 6).
     */
    @GetMapping("/fases/{faseId}/beneficios")
    @PreAuthorize("hasRole('ALUNO')")
    public List<BeneficioDaFaseDTO> listarBeneficiosDaFase(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID faseId) {
        return beneficiosDoAlunoService.listarDaFase(usuarioAutenticado.id(), faseId);
    }

    /**
     * XP total, nivel atual com a barra de progresso para o proximo, emblemas obtidos
     * e bloqueados, e os beneficios ganhos. RF06, RF07, RF35, RF77.
     */
    @GetMapping("/conquistas")
    @PreAuthorize("hasRole('ALUNO')")
    public ConquistasDTO obterConquistas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return conquistasService.obterConquistas(usuarioAutenticado.id());
    }
}
