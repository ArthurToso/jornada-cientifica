package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.dominio.Usuario;

import java.util.UUID;

/**
 * Representacao publica de um usuario, usada tanto nas respostas REST quanto na
 * {@link br.ufpr.jornadacientifica.identidade.IdentidadeFacade} para outros modulos.
 */
public record UsuarioDTO(UUID id, String nomeCompleto, String emailInstitucional, String papel) {

    public static UsuarioDTO de(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNomeCompleto(),
                usuario.getEmailInstitucional(),
                usuario.getPapel().name());
    }
}
