package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Retorna os dados do usuario autenticado (aluno ou professor).
     * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
     */
    @GetMapping("/eu")
    @PreAuthorize("isAuthenticated()")
    public UsuarioDTO eu(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return usuarioService.buscarPorId(usuarioAutenticado.id());
    }

    /**
     * Troca a senha do usuario autenticado, confirmando a senha atual. RF59.
     *
     * A conta alterada e sempre a do token: nao ha id na URL nem no corpo. 204 porque
     * nao ha o que devolver — a tela ja sabe o que pediu, e devolver o usuario aqui so
     * daria ao cliente uma copia que ele nao usa.
     */
    @PutMapping("/eu/senha")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody AlterarSenhaRequest requisicao) {
        usuarioService.alterarSenha(usuarioAutenticado.id(), requisicao);
    }

    /**
     * Troca o nome completo do usuario autenticado, aluno ou professor. RF48, RF57.
     * O e-mail institucional nao muda por aqui nem por nenhuma outra rota: RF60.
     * Devolve o usuario atualizado, para a tela trocar o nome no menu sem novo login.
     */
    @PutMapping("/eu/nome")
    @PreAuthorize("isAuthenticated()")
    public UsuarioDTO alterarNome(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody AlterarNomeRequest requisicao) {
        return usuarioService.alterarNome(usuarioAutenticado.id(), requisicao);
    }

    // --- telefone de WhatsApp (RF83) -------------------------------------------
    //
    // Rotas proprias, e nao um campo no /eu: o telefone e dado pessoal e nao pode
    // aparecer no UsuarioDTO, que tambem serve a login, turmas e fila de avaliacao.

    /** O telefone de WhatsApp do professor autenticado, ou nulo. RF83. */
    @GetMapping("/eu/whatsapp")
    @PreAuthorize("hasRole('PROFESSOR')")
    public TelefoneWhatsappDTO obterTelefoneWhatsapp(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return new TelefoneWhatsappDTO(usuarioService.obterTelefoneWhatsapp(usuarioAutenticado.id()).orElse(null));
    }

    /** Cadastra ou troca o telefone de WhatsApp, com ou sem mascara. RF83. */
    @PutMapping("/eu/whatsapp")
    @PreAuthorize("hasRole('PROFESSOR')")
    public TelefoneWhatsappDTO definirTelefoneWhatsapp(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody TelefoneWhatsappRequest requisicao) {
        return new TelefoneWhatsappDTO(
                usuarioService.definirTelefoneWhatsapp(usuarioAutenticado.id(), requisicao.telefone()));
    }

    /** Remove o telefone de WhatsApp. RF83. */
    @DeleteMapping("/eu/whatsapp")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerTelefoneWhatsapp(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        usuarioService.removerTelefoneWhatsapp(usuarioAutenticado.id());
    }

    @GetMapping("/eu/perfil-academico")
    @PreAuthorize("hasRole('ALUNO')")
    public PerfilAcademicoDTO obterPerfilAcademico(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return usuarioService.obterPerfilAcademico(usuarioAutenticado.id());
    }

    @PutMapping("/eu/perfil-academico")
    @PreAuthorize("hasRole('ALUNO')")
    public PerfilAcademicoDTO definirPerfilAcademico(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody PerfilAcademicoRequest requisicao) {
        return usuarioService.definirPerfilAcademico(usuarioAutenticado.id(), requisicao);
    }
}
