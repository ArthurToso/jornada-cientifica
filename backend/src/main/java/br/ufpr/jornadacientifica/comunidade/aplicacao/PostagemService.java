package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.NovaPostagemRequest;
import br.ufpr.jornadacientifica.comunidade.api.PostagemDTO;
import br.ufpr.jornadacientifica.comunidade.api.PostagemResumoDTO;
import br.ufpr.jornadacientifica.comunidade.dominio.ConteudoDaPostagem;
import br.ufpr.jornadacientifica.comunidade.dominio.Postagem;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Casos de uso das postagens da Comunidade (JC0058).
 *
 * <p>O modulo depende de {@code jornada} (a fase da postagem existe? qual o nome?) e de
 * {@code identidade} (qual o nome do autor?), sempre pela Facade. Nenhum dos dois
 * conhece a Comunidade.
 */
@Service
public class PostagemService {

    /** Mostrado se o usuario ou a fase deixarem de existir; hoje nenhum dos dois e apagado. */
    private static final String AUTOR_DESCONHECIDO = "Autor desconhecido";
    private static final String FASE_DESCONHECIDA = "Fase desconhecida";

    private final PostagemRepository postagemRepository;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;
    private final ObjectMapper objectMapper;

    public PostagemService(
            PostagemRepository postagemRepository,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade,
            ObjectMapper objectMapper) {
        this.postagemRepository = postagemRepository;
        this.jornadaFacade = jornadaFacade;
        this.identidadeFacade = identidadeFacade;
        this.objectMapper = objectMapper;
    }

    /**
     * Publica uma postagem no forum. RF42.
     *
     * O autorId vem do token, nunca do corpo: ninguem publica em nome de outra pessoa.
     */
    @Transactional
    public PostagemDTO publicar(UUID autorId, NovaPostagemRequest requisicao) {
        Postagem postagem;
        try {
            ConteudoDaPostagem.validar(requisicao.conteudo(), objectMapper);
            postagem = Postagem.publicar(
                    autorId, requisicao.faseId(), requisicao.titulo(), requisicao.conteudo(), Instant.now());
        } catch (IllegalArgumentException erro) {
            throw new PostagemInvalidaException(erro.getMessage());
        }
        if (!jornadaFacade.existeFase(postagem.getFaseId())) {
            throw new PostagemInvalidaException("A fase informada nao existe.");
        }

        postagemRepository.save(postagem);
        return montarPostagem(postagem);
    }

    /** Todas as postagens, mais recente primeiro. RF43. */
    @Transactional(readOnly = true)
    public List<PostagemResumoDTO> listar() {
        List<Postagem> postagens = postagemRepository.findAllByOrderByPublicadaEmDesc();

        Set<UUID> autores = new HashSet<>();
        for (Postagem postagem : postagens) {
            autores.add(postagem.getAutorId());
        }
        // Duas consultas para a lista inteira (nomes e fases), e nao duas por postagem.
        Map<UUID, String> nomesDosAutores = identidadeFacade.obterNomesDosUsuarios(autores);
        Map<UUID, FaseResumoDTO> fases = fasesPorId();

        List<PostagemResumoDTO> resultado = new ArrayList<>();
        for (Postagem postagem : postagens) {
            FaseResumoDTO fase = faseDa(postagem, fases);
            String nomeAutor = nomesDosAutores.getOrDefault(postagem.getAutorId(), AUTOR_DESCONHECIDO);
            resultado.add(new PostagemResumoDTO(
                    postagem.getId(),
                    postagem.getTitulo(),
                    postagem.getFaseId(),
                    fase.ordem(),
                    fase.nome(),
                    postagem.getAutorId(),
                    nomeAutor,
                    postagem.getPublicadaEm()));
        }
        return resultado;
    }

    /** A postagem completa, com o conteudo. RF44. */
    @Transactional(readOnly = true)
    public PostagemDTO obter(UUID postagemId) {
        Postagem postagem = postagemRepository.findById(postagemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Postagem nao encontrada."));
        return montarPostagem(postagem);
    }

    /** As fases do catalogo, para o seletor "fase relacionada" da nova postagem. RF42. */
    @Transactional(readOnly = true)
    public List<FaseResumoDTO> listarFases() {
        return jornadaFacade.listarResumosDasFases();
    }

    private PostagemDTO montarPostagem(Postagem postagem) {
        Map<UUID, String> nomes = identidadeFacade.obterNomesDosUsuarios(Set.of(postagem.getAutorId()));
        String nomeAutor = nomes.getOrDefault(postagem.getAutorId(), AUTOR_DESCONHECIDO);
        FaseResumoDTO fase = faseDa(postagem, fasesPorId());
        return new PostagemDTO(
                postagem.getId(),
                postagem.getTitulo(),
                postagem.getFaseId(),
                fase.ordem(),
                fase.nome(),
                postagem.getAutorId(),
                nomeAutor,
                postagem.getPublicadaEm(),
                postagem.getConteudo());
    }

    private Map<UUID, FaseResumoDTO> fasesPorId() {
        Map<UUID, FaseResumoDTO> fases = new HashMap<>();
        for (FaseResumoDTO fase : jornadaFacade.listarResumosDasFases()) {
            fases.put(fase.id(), fase);
        }
        return fases;
    }

    private FaseResumoDTO faseDa(Postagem postagem, Map<UUID, FaseResumoDTO> fases) {
        FaseResumoDTO fase = fases.get(postagem.getFaseId());
        if (fase == null) {
            return new FaseResumoDTO(postagem.getFaseId(), 0, FASE_DESCONHECIDA);
        }
        return fase;
    }
}
