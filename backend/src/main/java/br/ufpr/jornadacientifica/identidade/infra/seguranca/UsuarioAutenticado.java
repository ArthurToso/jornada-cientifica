package br.ufpr.jornadacientifica.identidade.infra.seguranca;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;

import java.util.UUID;

/**
 * Principal colocado no {@code SecurityContext} apos a validacao do JWT da requisicao.
 */
public record UsuarioAutenticado(UUID id, String emailInstitucional, Papel papel) {
}
