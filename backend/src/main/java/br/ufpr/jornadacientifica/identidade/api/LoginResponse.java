package br.ufpr.jornadacientifica.identidade.api;

public record LoginResponse(String token, UsuarioDTO usuario) {
}
