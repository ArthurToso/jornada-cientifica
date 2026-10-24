package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.api.AlterarNomeRequest;
import br.ufpr.jornadacientifica.identidade.api.AlterarSenhaRequest;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoDTO;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoRequest;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.SenhaAtualIncorretaException;
import br.ufpr.jornadacientifica.identidade.dominio.TelefoneWhatsapp;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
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

    /**
     * Troca a senha do usuario autenticado, conferindo antes a senha atual. RF59.
     *
     * O usuarioId vem do token, nunca do corpo da requisicao — e o que garante que
     * ninguem altere a conta de outra pessoa.
     *
     * A senha atual errada e 400 (SenhaAtualIncorretaException), e nao o 401 do login:
     * ver o Javadoc daquela classe.
     *
     * Nao existe passo de "salvar": a entidade foi carregada dentro da transacao, entao
     * o JPA descarrega a mudanca no commit (dirty checking). Chamar save aqui nao seria
     * errado, so redundante.
     */
    @Transactional
    public void alterarSenha(UUID usuarioId, AlterarSenhaRequest requisicao) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));

        if (!passwordEncoder.matches(requisicao.senhaAtual(), usuario.getSenhaHash())) {
            throw new SenhaAtualIncorretaException();
        }

        usuario.trocarSenha(passwordEncoder.encode(requisicao.novaSenha()));
    }

    /** Mesmo contrato de buscarPorIdSeExistir, resolvendo pelo e-mail institucional. */
    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarPorEmailSeExistir(String emailInstitucional) {
        return usuarioRepository.findByEmailInstitucional(emailInstitucional).map(UsuarioDTO::de);
    }

    /** Todos os usuarios com papel ALUNO, em ordem alfabetica de nome. */
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarAlunos() {
        List<Usuario> alunos = usuarioRepository.findByPapelOrderByNomeCompletoAsc(Papel.ALUNO);
        List<UsuarioDTO> resultado = new ArrayList<>();
        for (Usuario aluno : alunos) {
            resultado.add(UsuarioDTO.de(aluno));
        }
        return resultado;
    }

    /**
     * Nome completo de cada usuario pedido, em uma unica consulta (findAllById vira um
     * "where id in (...)"). Id que nao existe simplesmente nao aparece no mapa.
     *
     * Existe para listagens de outros modulos (a Comunidade, JC0058): chamar
     * buscarPorIdSeExistir uma vez por linha faria uma consulta por postagem.
     */
    @Transactional(readOnly = true)
    public Map<UUID, String> obterNomes(Collection<UUID> ids) {
        Map<UUID, String> nomes = new HashMap<>();
        for (Usuario usuario : usuarioRepository.findAllById(ids)) {
            nomes.put(usuario.getId(), usuario.getNomeCompleto());
        }
        return nomes;
    }

    // --- foto de perfil (RF58, JC0064, ADR-013) --------------------------------
    //
    // A identidade guarda so o id do arquivo. Quem recebe a imagem, grava no disco e
    // apaga a anterior e o modulo arquivo, que chama estes metodos pela IdentidadeFacade.
    // Assim a identidade continua sem depender de nenhum outro modulo.

    /**
     * Aponta o usuario para a foto nova e devolve a anterior, se havia, para o arquivo
     * apagar. Roda dentro da transacao de quem chama (o @Transactional daqui se junta a
     * ela), entao um erro depois desta linha desfaz a troca.
     */
    @Transactional
    public Optional<UUID> trocarFoto(UUID usuarioId, UUID fotoArquivoId) {
        Usuario usuario = buscar(usuarioId);
        UUID anterior = usuario.trocarFoto(fotoArquivoId);
        return Optional.ofNullable(anterior);
    }

    /** Tira a foto e devolve o id dela, se havia, para o arquivo apagar. */
    @Transactional
    public Optional<UUID> removerFoto(UUID usuarioId) {
        Usuario usuario = buscar(usuarioId);
        UUID anterior = usuario.removerFoto();
        return Optional.ofNullable(anterior);
    }

    /** O id do arquivo da foto do usuario; vazio se ele nao tem foto ou nao existe. */
    @Transactional(readOnly = true)
    public Optional<UUID> obterFoto(UUID usuarioId) {
        Optional<Usuario> usuario = usuarioRepository.findById(usuarioId);
        if (usuario.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(usuario.get().getFotoArquivoId());
    }

    private Usuario buscar(UUID usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
    }

    // --- telefone de WhatsApp (RF83) -------------------------------------------

    /** O telefone do usuario, so digitos; vazio quando nao cadastrado. */
    @Transactional(readOnly = true)
    public Optional<String> obterTelefoneWhatsapp(UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        return Optional.ofNullable(usuario.getTelefoneWhatsapp());
    }

    /**
     * Cadastra ou troca o telefone, como o professor digitou (com ou sem mascara). A
     * validacao e a normalizacao moram em TelefoneWhatsapp; aqui so se carrega e grava.
     *
     * @return o telefone gravado, so digitos.
     */
    @Transactional
    public String definirTelefoneWhatsapp(UUID usuarioId, String digitado) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        usuario.definirTelefoneWhatsapp(TelefoneWhatsapp.doQueFoiDigitado(digitado));
        return usuario.getTelefoneWhatsapp();
    }

    @Transactional
    public void removerTelefoneWhatsapp(UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        usuario.removerTelefoneWhatsapp();
    }

    @Transactional(readOnly = true)
    public PerfilAcademicoDTO obterPerfilAcademico(UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        return new PerfilAcademicoDTO(usuario.getCurso());
    }

    /**
     * Troca o nome do usuario autenticado. RF57. O id vem do token, nunca do corpo, e o
     * e-mail nao entra (RF60). Mesmo dirty checking de alterarSenha: sem save explicito.
     */
    @Transactional
    public UsuarioDTO alterarNome(UUID usuarioId, AlterarNomeRequest requisicao) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        usuario.alterarNome(requisicao.nomeCompleto());
        return UsuarioDTO.de(usuario);
    }

    @Transactional
    public PerfilAcademicoDTO definirPerfilAcademico(UUID usuarioId, PerfilAcademicoRequest requisicao) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        usuario.definirPerfilAcademico(requisicao.curso());
        return new PerfilAcademicoDTO(usuario.getCurso());
    }
}
