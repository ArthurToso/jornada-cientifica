package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        return UsuarioDTO.de(usuario);
    }

    /** Usado pela {@link br.ufpr.jornadacientifica.identidade.IdentidadeFacade}: outros
     * modulos tratam "usuario inexistente" como ausencia de valor, nao como erro. */
    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarPorIdSeExistir(UUID id) {
        return usuarioRepository.findById(id).map(UsuarioDTO::de);
    }

    /** Mesmo contrato de buscarPorIdSeExistir, resolvendo pelo e-mail institucional. */
    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarPorEmailSeExistir(String emailInstitucional) {
        return usuarioRepository.findByEmailInstitucional(emailInstitucional).map(UsuarioDTO::de);
    }
}
