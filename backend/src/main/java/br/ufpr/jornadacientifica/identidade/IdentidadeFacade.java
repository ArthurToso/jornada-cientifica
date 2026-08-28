package br.ufpr.jornadacientifica.identidade;

import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code identidade} para os demais modulos. Nenhum
 * outro modulo importa {@code identidade.dominio}, {@code identidade.infra} ou
 * {@code identidade.aplicacao} diretamente — nem guarda foreign key para
 * {@code idt_usuario}, apenas o UUID, resolvido aqui quando precisar dos dados.
 */
@Component
public class IdentidadeFacade {

    private final UsuarioService usuarioService;

    public IdentidadeFacade(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public Optional<UsuarioDTO> obterUsuario(UUID id) {
        return usuarioService.buscarPorIdSeExistir(id);
    }
}
