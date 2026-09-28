package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficioService;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.UsoDeBeneficioService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Cadastro dos beneficios pelo professor (RF76, ADR-009).
 *
 * O {@code @PreAuthorize} na classe vale para todos os metodos: so PROFESSOR entra.
 * Quem e o DONO de cada beneficio e checado depois, em BeneficioService — os dois sao
 * necessarios, como no TurmaController.
 */
@RestController
@RequestMapping("/api/professor/beneficios")
@PreAuthorize("hasRole('PROFESSOR')")
public class ProfessorBeneficioController {

    private final BeneficioService beneficioService;
    private final UsoDeBeneficioService usoDeBeneficioService;

    public ProfessorBeneficioController(
            BeneficioService beneficioService, UsoDeBeneficioService usoDeBeneficioService) {
        this.beneficioService = beneficioService;
        this.usoDeBeneficioService = usoDeBeneficioService;
    }

    /** Os beneficios do professor autenticado. RF76. */
    @GetMapping
    public List<BeneficioDTO> listar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return beneficioService.listarDoProfessor(usuarioAutenticado.id());
    }

    /** Cadastra um beneficio para uma fase, ja ativo e sem anexo. RF76. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficioDTO criar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody BeneficioRequest requisicao) {
        return beneficioService.criar(
                usuarioAutenticado.id(), requisicao.faseId(), requisicao.titulo(), requisicao.descricao());
    }

    /** Edita fase, titulo e descricao. RF76. */
    @PutMapping("/{beneficioId}")
    public BeneficioDTO editar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID beneficioId,
            @Valid @RequestBody BeneficioRequest requisicao) {
        return beneficioService.editar(
                beneficioId,
                usuarioAutenticado.id(),
                requisicao.faseId(),
                requisicao.titulo(),
                requisicao.descricao());
    }

    /**
     * Desativa: para de valer para as concessoes novas. RF76.
     *
     * POST numa sub-rota, e nao PATCH com um campo "ativo": desativar e reativar sao
     * duas acoes com nome, como os metodos de dominio que elas chamam.
     */
    @PostMapping("/{beneficioId}/desativacao")
    public BeneficioDTO desativar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return beneficioService.desativar(beneficioId, usuarioAutenticado.id());
    }

    /** Reativa: volta a valer para as concessoes novas. RF76. */
    @PostMapping("/{beneficioId}/reativacao")
    public BeneficioDTO reativar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return beneficioService.reativar(beneficioId, usuarioAutenticado.id());
    }

    /** Apaga o beneficio e o anexo dele. RF76. */
    @DeleteMapping("/{beneficioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        beneficioService.excluir(beneficioId, usuarioAutenticado.id());
    }

    /** Poe ou troca o anexo (PDF, PNG ou JPEG). RF76. */
    @PostMapping(path = "/{beneficioId}/anexo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BeneficioDTO anexar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID beneficioId,
            @RequestParam("anexo") MultipartFile anexo) {
        return beneficioService.anexar(beneficioId, usuarioAutenticado.id(), anexo);
    }

    /** Tira o anexo e o apaga. RF76. */
    @DeleteMapping("/{beneficioId}/anexo")
    public BeneficioDTO removerAnexo(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return beneficioService.removerAnexo(beneficioId, usuarioAutenticado.id());
    }

    // --- resgate pelo WhatsApp (RF84) -------------------------------------------

    /**
     * Liga o botao "Agendar pelo WhatsApp" para quem ganhou este beneficio. RF84.
     * Exige telefone cadastrado (400 sem ele). Vale mesmo depois das concessoes.
     */
    @PostMapping("/{beneficioId}/resgate-por-whatsapp")
    public BeneficioDTO ligarResgatePorWhatsapp(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return beneficioService.ligarResgatePorWhatsapp(beneficioId, usuarioAutenticado.id());
    }

    /** Desliga o resgate pelo WhatsApp. RF84. */
    @DeleteMapping("/{beneficioId}/resgate-por-whatsapp")
    public BeneficioDTO desligarResgatePorWhatsapp(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return beneficioService.desligarResgatePorWhatsapp(beneficioId, usuarioAutenticado.id());
    }

    // --- uso do beneficio (RF78) ------------------------------------------------

    /** Quem recebeu o beneficio e o estado de cada um. RF78. */
    @GetMapping("/{beneficioId}/concessoes")
    public List<ConcessaoDoBeneficioDTO> listarConcessoes(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID beneficioId) {
        return usoDeBeneficioService.listarConcessoes(beneficioId, usuarioAutenticado.id());
    }

    /** Marca que o aluno ja usou o beneficio. RF78. */
    @PostMapping("/{beneficioId}/concessoes/{concessaoId}/uso")
    public ConcessaoDoBeneficioDTO marcarComoUtilizado(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID beneficioId,
            @PathVariable UUID concessaoId) {
        return usoDeBeneficioService.marcarComoUtilizado(beneficioId, concessaoId, usuarioAutenticado.id());
    }

    /**
     * Desfaz uma marcacao errada. RF78.
     *
     * DELETE na rota, mas nada e apagado: o estado volta a "disponivel" e o desfazer entra
     * no historico, junto com a marcacao desfeita — como o DELETE da matricula.
     */
    @DeleteMapping("/{beneficioId}/concessoes/{concessaoId}/uso")
    public ConcessaoDoBeneficioDTO desfazerUso(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID beneficioId,
            @PathVariable UUID concessaoId) {
        return usoDeBeneficioService.desfazerUso(beneficioId, concessaoId, usuarioAutenticado.id());
    }
}
