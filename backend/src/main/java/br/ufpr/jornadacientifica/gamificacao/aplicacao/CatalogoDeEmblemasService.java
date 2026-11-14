package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.EmblemaDoCatalogoDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * O catalogo de emblemas visto pelo professor: listar e trocar o nome (RF90, JC0130).
 *
 * Separado de ConquistasService porque aquele e sempre relativo a um aluno (o que ele
 * ja ganhou), e aqui nao ha aluno no contexto — mesma razao de CatalogoDeFasesService
 * ser separado de TrilhaService no modulo jornada.
 */
@Service
public class CatalogoDeEmblemasService {

    private final EmblemaRepository emblemaRepository;

    public CatalogoDeEmblemasService(EmblemaRepository emblemaRepository) {
        this.emblemaRepository = emblemaRepository;
    }

    @Transactional(readOnly = true)
    public List<EmblemaDoCatalogoDTO> listar() {
        List<EmblemaDoCatalogoDTO> resultado = new ArrayList<>();
        for (Emblema emblema : emblemaRepository.findAllByOrderByOrdemExibicao()) {
            resultado.add(paraDTO(emblema));
        }
        return resultado;
    }

    /** Sem save(): o emblema foi lido nesta transacao e o JPA grava a troca no commit. */
    @Transactional
    public EmblemaDoCatalogoDTO renomear(int faseOrdem, String novoNome) {
        Emblema emblema = emblemaRepository.findByCriterioFaseOrdem(faseOrdem)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhuma medalha para a fase " + faseOrdem + "."));
        emblema.renomear(novoNome);
        return paraDTO(emblema);
    }

    private EmblemaDoCatalogoDTO paraDTO(Emblema emblema) {
        return new EmblemaDoCatalogoDTO(emblema.getCriterioFaseOrdem(), emblema.getNome());
    }
}
