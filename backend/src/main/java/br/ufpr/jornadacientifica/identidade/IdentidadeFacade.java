package br.ufpr.jornadacientifica.identidade;

import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoDTO;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoRequest;
import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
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

    /**
     * Resolve um usuario pelo e-mail institucional. Existe porque quem so conhece o
     * e-mail (a carga de demonstracao, e amanha o convite de aluno para uma turma) nao
     * tem como chegar ao UUID de outro jeito sem alcancar o repository de identidade.
     */
    public Optional<UsuarioDTO> obterUsuarioPorEmail(String emailInstitucional) {
        return usuarioService.buscarPorEmailSeExistir(emailInstitucional);
    }

    /**
     * Todos os alunos cadastrados, em ordem alfabetica. Quem esta ou nao em turma e
     * pergunta do modulo {@code turma}: aqui so se responde quem tem o papel ALUNO.
     */
    public List<UsuarioDTO> listarAlunos() {
        return usuarioService.listarAlunos();
    }

    /**
     * Nome completo de varios usuarios de uma vez, por id. Id inexistente fica fora do
     * mapa. So o nome, e nao o UsuarioDTO inteiro, porque quem pede (a Comunidade, para
     * mostrar o autor de cada postagem) nao precisa de e-mail nem papel.
     */
    public Map<UUID, String> obterNomesDosUsuarios(Collection<UUID> ids) {
        return usuarioService.obterNomes(ids);
    }

    /**
     * O telefone de WhatsApp do usuario, so digitos (55 + DDD + numero), ou vazio (RF83).
     * Metodo proprio, e nao campo do UsuarioDTO, para o numero nao vazar em listagens: so
     * quem precisa pede, e hoje e so o link de resgate de beneficio (JC0088).
     */
    public Optional<String> obterTelefoneWhatsapp(UUID usuarioId) {
        return usuarioService.obterTelefoneWhatsapp(usuarioId);
    }

    /**
     * Aponta o usuario para a foto de perfil recem-guardada pelo modulo arquivo e
     * devolve a anterior, se havia, para o arquivo apagar (JC0064, ADR-013).
     *
     * Quem chama e o arquivo, e nao o contrario, de proposito: arquivo ja depende de
     * turma, que depende de identidade. Se identidade chamasse arquivo, os tres
     * formariam um ciclo.
     */
    public Optional<UUID> trocarFotoDePerfil(UUID usuarioId, UUID fotoArquivoId) {
        return usuarioService.trocarFoto(usuarioId, fotoArquivoId);
    }

    /** Tira a foto de perfil e devolve o id dela, se havia (JC0064). */
    public Optional<UUID> removerFotoDePerfil(UUID usuarioId) {
        return usuarioService.removerFoto(usuarioId);
    }

    /** O id do arquivo da foto de perfil; vazio sem foto (JC0064). */
    public Optional<UUID> obterFotoDePerfil(UUID usuarioId) {
        return usuarioService.obterFoto(usuarioId);
    }

    public PerfilAcademicoDTO obterPerfilAcademico(UUID usuarioId) {
        return usuarioService.obterPerfilAcademico(usuarioId);
    }

    public PerfilAcademicoDTO definirPerfilAcademico(UUID usuarioId, PerfilAcademicoRequest requisicao) {
        return usuarioService.definirPerfilAcademico(usuarioId, requisicao);
    }
}
