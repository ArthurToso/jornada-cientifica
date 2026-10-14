package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.NovaPostagemRequest;
import br.ufpr.jornadacientifica.comunidade.api.PostagemDTO;
import br.ufpr.jornadacientifica.comunidade.api.PostagemResumoDTO;
import br.ufpr.jornadacientifica.comunidade.dominio.ConteudoDaPostagem;
import br.ufpr.jornadacientifica.comunidade.dominio.Postagem;
import br.ufpr.jornadacientifica.comunidade.infra.ComentarioRepository;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.access.AccessDeniedException;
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
    private final ComentarioRepository comentarioRepository;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;
    private final ObjectMapper objectMapper;

    public PostagemService(
            PostagemRepository postagemRepository,
            ComentarioRepository comentarioRepository,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade,
            ObjectMapper objectMapper) {
        this.postagemRepository = postagemRepository;
        this.comentarioRepository = comentarioRepository;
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
    public PostagemDTO publicar(UUID autorId, boolean ehProfessor, NovaPostagemRequest requisicao) {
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
        // Quem acabou de publicar e o autor: sempre pode excluir o que escreveu (RF46).
        return montarPostagem(postagem, true, ehProfessor);
    }

    /** Todas as postagens, mais recente primeiro. RF43. */
    @Transactional(readOnly = true)
    public List<PostagemResumoDTO> listar() {
        List<Postagem> postagens = postagemRepository.findAllByOrderByFixadaDescFixadaEmDescPublicadaEmDesc();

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
                    postagem.getPublicadaEm(),
                    postagem.isFixada()));
        }
        return resultado;
    }

    /**
     * A postagem completa, com o conteudo. RF44.
     *
     * Recebe quem esta vendo so para responder {@code podeExcluir}; o que a postagem
     * mostra e igual para todos.
     */
    @Transactional(readOnly = true)
    public PostagemDTO obter(UUID postagemId, UUID usuarioId, boolean ehProfessor) {
        Postagem postagem = buscar(postagemId);
        boolean podeExcluir = postagem.podeSerExcluidaPor(usuarioId, ehProfessor);
        return montarPostagem(postagem, podeExcluir, ehProfessor);
    }

    /**
     * Fixa ou desafixa a postagem no topo do forum. RF61.
     *
     * So professor chega aqui: o @PreAuthorize("hasRole('PROFESSOR')") do controller
     * devolve 403 ao aluno antes de o metodo rodar. Qualquer professor fixa qualquer
     * postagem, porque o forum e um so.
     *
     * Nao ha "salvar": a postagem foi carregada nesta transacao, e o JPA grava a mudanca
     * no commit (dirty checking).
     */
    @Transactional
    public PostagemDTO definirFixacao(UUID postagemId, boolean fixada, UUID professorId) {
        Postagem postagem = buscar(postagemId);
        if (fixada) {
            postagem.fixar(Instant.now());
        } else {
            postagem.desafixar();
        }
        boolean podeExcluir = postagem.podeSerExcluidaPor(professorId, true);
        return montarPostagem(postagem, podeExcluir, true);
    }

    /**
     * Exclui a postagem e os comentarios dela. RF46 (autor), RF47 (professor).
     *
     * A exclusao apaga de verdade (decisao de 14/10/2026): a regra de historico
     * permanente do CLAUDE.md vale para submissoes e feedbacks, nao para o forum.
     *
     * A ordem importa: primeiro os comentarios, depois a postagem. A FK de
     * com_comentario para com_postagem (V43) nao tem ON DELETE, de proposito: se esta
     * ordem for invertida, o banco recusa em vez de deixar comentario orfao. As duas
     * exclusoes estao na mesma transacao (@Transactional), entao ou somem as duas ou
     * nenhuma.
     *
     * @throws AccessDeniedException se quem pede nao e o autor nem professor (vira 403)
     */
    @Transactional
    public void excluir(UUID postagemId, UUID usuarioId, boolean ehProfessor) {
        Postagem postagem = buscar(postagemId);
        if (!postagem.podeSerExcluidaPor(usuarioId, ehProfessor)) {
            throw new AccessDeniedException("So o autor ou um professor exclui esta postagem.");
        }
        comentarioRepository.deleteAllByPostagemId(postagemId);
        postagemRepository.delete(postagem);
    }

    /** As fases do catalogo, para o seletor "fase relacionada" da nova postagem. RF42. */
    @Transactional(readOnly = true)
    public List<FaseResumoDTO> listarFases() {
        return jornadaFacade.listarResumosDasFases();
    }

    private Postagem buscar(UUID postagemId) {
        return postagemRepository.findById(postagemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Postagem nao encontrada."));
    }

    /** podeFixar e o proprio ehProfessor: fixar e acao so de professor (RF61). */
    private PostagemDTO montarPostagem(Postagem postagem, boolean podeExcluir, boolean podeFixar) {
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
                postagem.getConteudo(),
                podeExcluir,
                postagem.isFixada(),
                podeFixar);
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
