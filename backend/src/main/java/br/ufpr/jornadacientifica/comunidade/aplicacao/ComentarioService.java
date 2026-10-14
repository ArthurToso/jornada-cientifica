package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.ComentarioDTO;
import br.ufpr.jornadacientifica.comunidade.api.NovoComentarioRequest;
import br.ufpr.jornadacientifica.comunidade.dominio.Comentario;
import br.ufpr.jornadacientifica.comunidade.infra.ComentarioRepository;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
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
        return montar(comentario, nomes);
    }

    /** Comentarios da postagem, do mais antigo para o mais recente. RF45, RF65. */
    @Transactional(readOnly = true)
    public List<ComentarioDTO> listar(UUID postagemId) {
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
            resultado.add(montar(comentario, nomes));
        }
        return resultado;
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

    private ComentarioDTO montar(Comentario comentario, Map<UUID, String> nomes) {
        String nomeAutor = nomes.getOrDefault(comentario.getAutorId(), AUTOR_DESCONHECIDO);
        return new ComentarioDTO(
                comentario.getId(),
                comentario.getPostagemId(),
                comentario.getAutorId(),
                nomeAutor,
                comentario.getConteudo(),
                comentario.getPublicadoEm());
    }
}
