package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Monta uma leitura do artigo usando o valor do momento de cada etapa. */
@Service
public class MontagemArtigoService {

    private final JornadaFacade jornadaFacade;
    private final SubmissaoFacade submissaoFacade;

    public MontagemArtigoService(JornadaFacade jornadaFacade, SubmissaoFacade submissaoFacade) {
        this.jornadaFacade = jornadaFacade;
        this.submissaoFacade = submissaoFacade;
    }

    @Transactional(readOnly = true)
    public ArtigoMontadoDTO montar(UUID jornadaId) {
        return montarAteFase(jornadaId, 5);
    }

    @Transactional(readOnly = true)
    public ArtigoMontadoDTO montarAteFase(UUID jornadaId, int faseLimite) {
        return montar(jornadaId, faseLimite, true);
    }

    @Transactional(readOnly = true)
    public ArtigoMontadoDTO montarDisponivelAteFase(UUID jornadaId, int faseLimite) {
        return montar(jornadaId, faseLimite, false);
    }

    private ArtigoMontadoDTO montar(UUID jornadaId, int faseLimite, boolean exigirTodasAsSecoes) {
        if (jornadaFacade.obterJornadaPorId(jornadaId).isEmpty()) {
            throw new SecaoObrigatoriaAusenteException("A jornada informada nao existe.");
        }
        if (faseLimite < 1 || faseLimite > 5) {
            throw new IllegalArgumentException("A fase do preview deve estar entre 1 e 5.");
        }

        List<SecaoArtigoDTO> secoes = new ArrayList<>();
        adicionar(secoes, jornadaId, 1, 1, "titulo", "T\u00edtulo do Artigo", exigirTodasAsSecoes);
        if (faseLimite >= 2) {
            adicionar(secoes, jornadaId, 2, 2, "introducao", "Introdu\u00e7\u00e3o", exigirTodasAsSecoes);
            adicionar(secoes, jornadaId, 2, 3, "fundamentacao", "Fundamenta\u00e7\u00e3o Te\u00f3rica", exigirTodasAsSecoes);
        }
        if (faseLimite >= 3) {
            adicionar(secoes, jornadaId, 3, 1, "metodologia", "Metodologia", exigirTodasAsSecoes);
        }
        if (faseLimite >= 4) {
            adicionar(secoes, jornadaId, 4, 1, "resultados", "Resultados", exigirTodasAsSecoes);
        }
        if (faseLimite >= 5) {
            adicionar(secoes, jornadaId, 5, 1, "resumo", "Resumo", exigirTodasAsSecoes);
            adicionar(secoes, jornadaId, 5, 2, "conclusao", "Conclus\u00e3o", exigirTodasAsSecoes);
            adicionar(secoes, jornadaId, 5, 3, "palavras-chave", "Palavras-chave", exigirTodasAsSecoes);
        }
        return new ArtigoMontadoDTO(jornadaId, List.copyOf(secoes));
    }

    private void adicionar(
            List<SecaoArtigoDTO> secoes,
            UUID jornadaId,
            int ordemDaFase,
            int ordemDaEtapa,
            String chave,
            String nomeEsperado,
            boolean exigirSubmissao) {
        List<EtapaDTO> etapas = jornadaFacade.listarEtapasDaFase(ordemDaFase);
        EtapaDTO etapa = encontrarEtapa(etapas, ordemDaEtapa, nomeEsperado);
        SubmissaoDTO submissao = submissaoFacade.obterValorDoMomento(jornadaId, etapa.id()).orElse(null);
        if (submissao == null) {
            if (exigirSubmissao) {
                throw new SecaoObrigatoriaAusenteException(
                        "A secao obrigatoria '" + nomeEsperado + "' ainda nao foi submetida.");
            }
            return;
        }
        secoes.add(new SecaoArtigoDTO(chave, nomeEsperado, etapa.id(), submissao.formato(), submissao.conteudo()));
    }

    private EtapaDTO encontrarEtapa(List<EtapaDTO> etapas, int ordem, String nomeEsperado) {
        for (EtapaDTO etapa : etapas) {
            if (etapa.nome().equals(nomeEsperado)) {
                return etapa;
            }
        }
        throw new SecaoObrigatoriaAusenteException(
                "A etapa obrigatoria '" + nomeEsperado + "' nao esta configurada.");
    }
}
