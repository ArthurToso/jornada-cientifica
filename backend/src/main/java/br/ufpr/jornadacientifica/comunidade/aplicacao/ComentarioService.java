package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.ComentarioDTO;
import br.ufpr.jornadacientifica.comunidade.api.NovoComentarioRequest;
import br.ufpr.jornadacientifica.comunidade.dominio.Comentario;
import br.ufpr.jornadacientifica.comunidade.infra.ComentarioRepository;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Casos de uso dos comentarios da Comunidade (JC0059).
 *
 * <p>Usa o PostagemRepository diretamente porque postagem e comentario sao do mesmo
 * modulo; a regra de "so pela Facade" vale entre modulos diferentes.
 */
@Service
public class ComentarioService {

    /** Mesmo texto da postagem: o usuario existe hoje, mas a Facade pode nao achar. */
    private static final String AUTOR_DESCONHECIDO = "Autor desconhecido";

    private final ComentarioRepository comentarioRepository;
    private final PostagemRepository postagemRepository;
    private final IdentidadeFacade identidadeFacade;

    public ComentarioService(
            ComentarioRepository comentarioRepository,
            PostagemRepository postagemRepository,
            IdentidadeFacade identidadeFacade) {
        this.comentarioRepository = comentarioRepository;
        this.postagemRepository = postagemRepository;
        this.identidadeFacade = identidadeFacade;
    }

    /**
     * Comenta numa postagem. RF45, RF64.
     *
     * O autorId vem do token, nunca do corpo: ninguem comenta em nome de outra pessoa.
     */
    @Transactional
    public ComentarioDTO comentar(UUID autorId, UUID postagemId, NovoComentarioRequest requisicao) {
        exigirPostagem(postagemId);

        Comentario comentario;
        try {
            comentario = Comentario.comentar(postagemId, autorId, requisicao.conteudo(), Instant.now());
        } catch (IllegalArgumentException erro) {
            throw new ComentarioInvalidoException(erro.getMessage());
        }
        comentarioRepository.save(comentario);

        Map<UUID, String> nomes = identidadeFacade.obterNomesDosUsuarios(Set.of(autorId));
        // Quem acabou de comentar e o autor: sempre pode excluir o que escreveu (RF46).
        return montar(comentario, nomes, true);
    }

    /**
     * Comentarios da postagem, do mais antigo para o mais recente. RF45, RF65.
     *
     * Recebe quem esta vendo so para responder {@code podeExcluir} em cada comentario.
     */
    @Transactional(readOnly = true)
    public List<ComentarioDTO> listar(UUID postagemId, UUID usuarioId, boolean ehProfessor) {
        exigirPostagem(postagemId);

        List<Comentario> comentarios = comentarioRepository.findAllByPostagemIdOrderByPublicadoEmAsc(postagemId);

        Set<UUID> autores = new HashSet<>();
        for (Comentario comentario : comentarios) {
            autores.add(comentario.getAutorId());
        }
        // Uma consulta de nomes para a lista inteira, e nao uma por comentario.
        Map<UUID, String> nomes = identidadeFacade.obterNomesDosUsuarios(autores);

        List<ComentarioDTO> resultado = new ArrayList<>();
        for (Comentario comentario : comentarios) {
            boolean podeExcluir = comentario.podeSerExcluidoPor(usuarioId, ehProfessor);
            resultado.add(montar(comentario, nomes, podeExcluir));
        }
        return resultado;
    }

    /**
     * Exclui um comentario. RF46 (autor), RF47 (professor). Apaga de verdade (decisao de
     * 14/10/2026).
     *
     * @throws AccessDeniedException se quem pede nao e o autor nem professor (vira 403)
     */
    @Transactional
    public void excluir(UUID comentarioId, UUID usuarioId, boolean ehProfessor) {
        Comentario comentario = comentarioRepository.findById(comentarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Comentario nao encontrado."));
        if (!comentario.podeSerExcluidoPor(usuarioId, ehProfessor)) {
            throw new AccessDeniedException("So o autor ou um professor exclui este comentario.");
        }
        comentarioRepository.delete(comentario);
    }

    /**
     * 404 para postagem que nao existe, nos dois casos de uso. No POST, sem esta
     * checagem a FK da V43 recusaria a gravacao com um erro de banco (500), e nao com a
     * resposta clara de "postagem nao encontrada".
     */
    private void exigirPostagem(UUID postagemId) {
        if (!postagemRepository.existsById(postagemId)) {
            throw new RecursoNaoEncontradoException("Postagem nao encontrada.");
        }
    }

    private ComentarioDTO montar(Comentario comentario, Map<UUID, String> nomes, boolean podeExcluir) {
        String nomeAutor = nomes.getOrDefault(comentario.getAutorId(), AUTOR_DESCONHECIDO);
        return new ComentarioDTO(
                comentario.getId(),
                comentario.getPostagemId(),
                comentario.getAutorId(),
                nomeAutor,
                comentario.getConteudo(),
                comentario.getPublicadoEm(),
                podeExcluir);
    }
}
