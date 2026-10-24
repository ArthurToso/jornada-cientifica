package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.api.AlterarNomeRequest;
import br.ufpr.jornadacientifica.identidade.api.AlterarSenhaRequest;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.SenhaAtualIncorretaException;
import br.ufpr.jornadacientifica.identidade.dominio.TelefoneWhatsapp;
import br.ufpr.jornadacientifica.identidade.dominio.TelefoneWhatsappInvalidoException;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cobre a troca de senha (RF59): senha atual conferida antes, e nunca senha em texto puro. */
class UsuarioServiceTest {

    private static final String HASH_ANTIGO = "hash-da-senha-antiga";
    private static final String SENHA_ATUAL = "senha-atual-correta";
    private static final String SENHA_NOVA = "senha-nova-bem-forte";

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    private final UsuarioService usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);

    private final Usuario usuario =
            new Usuario("Aluno Um", "aluno1@ufpr.br", HASH_ANTIGO, Papel.ALUNO);

    @Test
    void alterarNomeDevolveOUsuarioComONomeNovo() {
        prepararUsuarioEncontrado();

        UsuarioDTO resultado = usuarioService.alterarNome(usuario.getId(), new AlterarNomeRequest("Aluno Renomeado"));

        assertThat(resultado.nomeCompleto()).isEqualTo("Aluno Renomeado");
        assertThat(usuario.getNomeCompleto()).isEqualTo("Aluno Renomeado");
    }

    @Test
    void deveTrocarASenhaQuandoASenhaAtualConfere() {
        prepararUsuarioEncontrado();
        when(passwordEncoder.matches(SENHA_ATUAL, HASH_ANTIGO)).thenReturn(true);
        when(passwordEncoder.encode(SENHA_NOVA)).thenReturn("hash-da-senha-nova");

        usuarioService.alterarSenha(usuario.getId(), new AlterarSenhaRequest(SENHA_ATUAL, SENHA_NOVA));

        assertThat(usuario.getSenhaHash()).isEqualTo("hash-da-senha-nova");
    }

    @Test
    void deveGuardarOHashENuncaASenhaDigitada() {
        prepararUsuarioEncontrado();
        when(passwordEncoder.matches(SENHA_ATUAL, HASH_ANTIGO)).thenReturn(true);
        when(passwordEncoder.encode(SENHA_NOVA)).thenReturn("hash-da-senha-nova");

        usuarioService.alterarSenha(usuario.getId(), new AlterarSenhaRequest(SENHA_ATUAL, SENHA_NOVA));

        assertThat(usuario.getSenhaHash()).isNotEqualTo(SENHA_NOVA);
    }

    @Test
    void deveRecusarQuandoASenhaAtualNaoConfere() {
        prepararUsuarioEncontrado();
        when(passwordEncoder.matches("senha-errada", HASH_ANTIGO)).thenReturn(false);

        assertThatThrownBy(() ->
                usuarioService.alterarSenha(usuario.getId(), new AlterarSenhaRequest("senha-errada", SENHA_NOVA)))
                .isInstanceOf(SenhaAtualIncorretaException.class);
    }

    /** A senha antiga precisa continuar valendo quando a operacao falha. */
    @Test
    void naoDeveMexerNoHashQuandoASenhaAtualNaoConfere() {
        prepararUsuarioEncontrado();
        when(passwordEncoder.matches("senha-errada", HASH_ANTIGO)).thenReturn(false);

        assertThatThrownBy(() ->
                usuarioService.alterarSenha(usuario.getId(), new AlterarSenhaRequest("senha-errada", SENHA_NOVA)))
                .isInstanceOf(SenhaAtualIncorretaException.class);

        assertThat(usuario.getSenhaHash()).isEqualTo(HASH_ANTIGO);
    }

    @Test
    void deveRecusarUsuarioInexistente() {
        UUID desconhecido = UUID.randomUUID();
        when(usuarioRepository.findById(desconhecido)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                usuarioService.alterarSenha(desconhecido, new AlterarSenhaRequest(SENHA_ATUAL, SENHA_NOVA)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    /**
     * RF75: a lista de alunos sem turma parte desta consulta. Professor nunca entra,
     * porque o filtro pelo papel e feito no banco, e nao depois.
     */
    @Test
    void listarAlunosPedeAoBancoSoQuemTemPapelAluno() {
        when(usuarioRepository.findByPapelOrderByNomeCompletoAsc(Papel.ALUNO)).thenReturn(List.of(usuario));

        List<UsuarioDTO> alunos = usuarioService.listarAlunos();

        assertThat(alunos).extracting(UsuarioDTO::emailInstitucional).containsExactly("aluno1@ufpr.br");
        verify(usuarioRepository, never()).findByPapelOrderByNomeCompletoAsc(Papel.PROFESSOR);
    }

    private void prepararUsuarioEncontrado() {
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
    }

    // --- telefone de WhatsApp (RF83) ---

    @Test
    void gravaOTelefoneNormalizado() {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        when(usuarioRepository.findById(professor.getId())).thenReturn(Optional.of(professor));

        String gravado = usuarioService.definirTelefoneWhatsapp(professor.getId(), "+55 (41) 99999-8888");

        assertThat(gravado).isEqualTo("5541999998888");
        assertThat(usuarioService.obterTelefoneWhatsapp(professor.getId())).contains("5541999998888");
    }

    @Test
    void numeroInvalidoNaoTocaNoTelefoneAtual() {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        professor.definirTelefoneWhatsapp(TelefoneWhatsapp.doQueFoiDigitado("41999998888"));
        when(usuarioRepository.findById(professor.getId())).thenReturn(Optional.of(professor));

        assertThatThrownBy(() -> usuarioService.definirTelefoneWhatsapp(professor.getId(), "9999"))
                .isInstanceOf(TelefoneWhatsappInvalidoException.class);
        assertThat(professor.getTelefoneWhatsapp()).isEqualTo("5541999998888");
    }

    @Test
    void removerDeixaSemTelefone() {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        professor.definirTelefoneWhatsapp(TelefoneWhatsapp.doQueFoiDigitado("41999998888"));
        when(usuarioRepository.findById(professor.getId())).thenReturn(Optional.of(professor));

        usuarioService.removerTelefoneWhatsapp(professor.getId());

        assertThat(usuarioService.obterTelefoneWhatsapp(professor.getId())).isEmpty();
    }

    // --- nomes em lote (JC0058) ------------------------------------------------

    @Test
    void obterNomesDevolveONomeDeCadaIdEncontrado() {
        Usuario outro = new Usuario("Bruno Lima", "bruno@ufpr.br", "hash", Papel.ALUNO);
        UUID inexistente = UUID.randomUUID();
        List<UUID> ids = List.of(usuario.getId(), outro.getId(), inexistente);
        when(usuarioRepository.findAllById(ids)).thenReturn(List.of(usuario, outro));

        Map<UUID, String> nomes = usuarioService.obterNomes(ids);

        assertThat(nomes)
                .containsEntry(usuario.getId(), "Aluno Um")
                .containsEntry(outro.getId(), "Bruno Lima")
                .doesNotContainKey(inexistente);
    }

    // --- foto de perfil (JC0064) -----------------------------------------------

    @Test
    void trocarFotoDevolveAAnterior() {
        UUID primeira = UUID.randomUUID();
        usuario.trocarFoto(primeira);
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        UUID nova = UUID.randomUUID();

        Optional<UUID> anterior = usuarioService.trocarFoto(usuario.getId(), nova);

        assertThat(anterior).contains(primeira);
        assertThat(usuario.getFotoArquivoId()).isEqualTo(nova);
    }

    @Test
    void obterFotoDeUsuarioSemFotoOuInexistenteEVazio() {
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        UUID inexistente = UUID.randomUUID();
        when(usuarioRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThat(usuarioService.obterFoto(usuario.getId())).isEmpty();
        assertThat(usuarioService.obterFoto(inexistente)).isEmpty();
    }
}
