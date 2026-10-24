package br.ufpr.jornadacientifica.submissao;

import br.ufpr.jornadacientifica.submissao.aplicacao.SubmissaoService;
import br.ufpr.jornadacientifica.submissao.api.SecaoDoArtigoFinalDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.ConteudoRico;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code submissao} para os demais modulos. Nenhum
 * outro modulo consome isso ainda — Feedback fica no mesmo modulo e acessa Submissao
 * direto via repository — mas o padrao arquitetural exige a Facade junto das
 * entidades, nao so quando surge o primeiro consumidor externo (mesmo criterio usado
 * em IdentidadeFacade e JornadaFacade).
 */
@Component
public class SubmissaoFacade {

    private final SubmissaoService submissaoService;

    public SubmissaoFacade(SubmissaoService submissaoService) {
        this.submissaoService = submissaoService;
    }

    public Optional<SubmissaoDTO> obterSubmissao(UUID submissaoId) {
        return submissaoService.buscarPorIdSeExistir(submissaoId);
    }

    /** Regra 4 — ver SubmissaoService.valorDoMomento. */
    public Optional<SubmissaoDTO> obterValorDoMomento(UUID jornadaId, UUID etapaId) {
        return submissaoService.valorDoMomento(jornadaId, etapaId);
    }

    /** A ultima versao enviada, aprovada ou nao. Ver SubmissaoService.maisRecente. */
    public Optional<SubmissaoDTO> obterMaisRecente(UUID jornadaId, UUID etapaId) {
        return submissaoService.maisRecente(jornadaId, etapaId);
    }

    /** As secoes de um conteudo no formato ARTIGO_FINAL. JC0066, ADR-014. */
    public List<SecaoDoArtigoFinalDTO> lerSecoesDoArtigoFinal(String conteudo) {
        return submissaoService.lerSecoesDoArtigoFinal(conteudo);
    }

    public static void validarConteudoRico(String delta, ObjectMapper mapper) {
        ConteudoRico.validar(delta, mapper);
    }
}
