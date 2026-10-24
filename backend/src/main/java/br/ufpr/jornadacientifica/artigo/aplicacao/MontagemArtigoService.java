package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import br.ufpr.jornadacientifica.submissao.api.SecaoDoArtigoFinalDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Monta uma leitura do artigo. Duas fontes possiveis (ADR-014):
 *
 * <ul>
 *   <li>o artigo final, quando a etapa de edicao final tem valor do momento no formato
 *       ARTIGO_FINAL: cada secao vem de la, com os ajustes que o aluno fez;
 *   <li>senao, o valor do momento de cada etapa de origem, uma por secao.
 * </ul>
 */
@Service
public class MontagemArtigoService {

    private static final String TIPO_ARTIGO_FINAL = "ARTIGO_FINAL";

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

    /**
     * As secoes do artigo, na ordem, ate a fase pedida. E o UNICO lugar que sabe quais
     * secoes o artigo tem: a montagem, o preview, a exportacao e o rascunho da edicao
     * final (EdicaoFinalService) leem daqui.
     *
     * A ordem e a que a exportacao sempre usou. A ordem definitiva e duvida em aberto
     * com a orientadora (JC0093, #155): quando mudar, muda so aqui.
     */
    List<DefinicaoDeSecao> secoesDoArtigo(int faseLimite) {
        List<DefinicaoDeSecao> secoes = new ArrayList<>();
        secoes.add(new DefinicaoDeSecao("titulo", 1, "Título do Artigo"));
        if (faseLimite >= 2) {
            secoes.add(new DefinicaoDeSecao("introducao", 2, "Introdução"));
            secoes.add(new DefinicaoDeSecao("fundamentacao", 2, "Fundamentação Teórica"));
        }
        if (faseLimite >= 3) {
            secoes.add(new DefinicaoDeSecao("metodologia", 3, "Metodologia"));
        }
        if (faseLimite >= 4) {
            secoes.add(new DefinicaoDeSecao("resultados", 4, "Resultados"));
        }
        if (faseLimite >= 5) {
            secoes.add(new DefinicaoDeSecao("resumo", 5, "Resumo"));
            secoes.add(new DefinicaoDeSecao("conclusao", 5, "Conclusão"));
            secoes.add(new DefinicaoDeSecao("palavras-chave", 5, "Palavras-chave"));
        }
        return secoes;
    }

    /**
     * A etapa de edicao final da Fase 5, achada pelo tipo de producao e nao pelo nome:
     * o nome e texto configuravel em banco (RNF14), o tipo e o que o sistema entende.
     */
    Optional<EtapaDTO> encontrarEtapaDoArtigoFinal() {
        for (EtapaDTO etapa : jornadaFacade.listarEtapasDaFase(5)) {
            if (TIPO_ARTIGO_FINAL.equals(etapa.tipoProducao())) {
                return Optional.of(etapa);
            }
        }
        return Optional.empty();
    }

    EtapaDTO encontrarEtapaDeOrigem(DefinicaoDeSecao definicao) {
        for (EtapaDTO etapa : jornadaFacade.listarEtapasDaFase(definicao.ordemDaFase())) {
            if (etapa.nome().equals(definicao.nomeDaEtapa())) {
                return etapa;
            }
        }
        throw new SecaoObrigatoriaAusenteException(
                "A etapa obrigatoria '" + definicao.nomeDaEtapa() + "' nao esta configurada.");
    }

    /** Null quando o artigo final nao tem secao com essa chave. */
    static SecaoDoArtigoFinalDTO procurarSecao(List<SecaoDoArtigoFinalDTO> secoes, String chave) {
        for (SecaoDoArtigoFinalDTO secao : secoes) {
            if (secao.chave().equals(chave)) {
                return secao;
            }
        }
        return null;
    }

    private ArtigoMontadoDTO montar(UUID jornadaId, int faseLimite, boolean exigirTodasAsSecoes) {
        if (jornadaFacade.obterJornadaPorId(jornadaId).isEmpty()) {
            throw new SecaoObrigatoriaAusenteException("A jornada informada nao existe.");
        }
        if (faseLimite < 1 || faseLimite > 5) {
            throw new IllegalArgumentException("A fase do preview deve estar entre 1 e 5.");
        }

        // So o artigo inteiro (fase 5) pode vir do artigo final: o preview de uma fase
        // anterior mostra o que o aluno tinha ate ali, secao por secao.
        if (faseLimite == 5) {
            Optional<SubmissaoDTO> artigoFinal = valorDoMomentoDoArtigoFinal(jornadaId);
            if (artigoFinal.isPresent()) {
                return montarPeloArtigoFinal(jornadaId, artigoFinal.get(), exigirTodasAsSecoes);
            }
        }
        return montarPelasEtapasDeOrigem(jornadaId, faseLimite, exigirTodasAsSecoes);
    }

    /**
     * Regra 4 pela Facade: a versao aprovada do artigo final, ou a mais recente enviada.
     * Vazio quando nao ha nenhuma, ou quando a que vale ainda e uma submissao antiga em
     * TEXTO_RICO, de antes da V47 — essa nunca foi lida pela exportacao e continua nao
     * sendo.
     */
    private Optional<SubmissaoDTO> valorDoMomentoDoArtigoFinal(UUID jornadaId) {
        Optional<EtapaDTO> etapaFinal = encontrarEtapaDoArtigoFinal();
        if (etapaFinal.isEmpty()) {
            return Optional.empty();
        }
        Optional<SubmissaoDTO> valor = submissaoFacade.obterValorDoMomento(jornadaId, etapaFinal.get().id());
        if (valor.isEmpty() || !TIPO_ARTIGO_FINAL.equals(valor.get().formato())) {
            return Optional.empty();
        }
        return valor;
    }

    /**
     * A ordem e os titulos vem de secoesDoArtigo, e nao da ordem gravada no JSON: assim o
     * titulo e sempre a primeira secao, que e o que a exportacao espera, mesmo que o JSON
     * tenha chegado em outra ordem.
     */
    private ArtigoMontadoDTO montarPeloArtigoFinal(
            UUID jornadaId, SubmissaoDTO artigoFinal, boolean exigirTodasAsSecoes) {
        List<SecaoDoArtigoFinalDTO> enviadas = submissaoFacade.lerSecoesDoArtigoFinal(artigoFinal.conteudo());
        List<SecaoArtigoDTO> secoes = new ArrayList<>();
        for (DefinicaoDeSecao definicao : secoesDoArtigo(5)) {
            SecaoDoArtigoFinalDTO enviada = procurarSecao(enviadas, definicao.chave());
            if (enviada == null) {
                if (exigirTodasAsSecoes) {
                    throw new SecaoObrigatoriaAusenteException(
                            "O artigo final nao tem a secao '" + definicao.nomeDaEtapa() + "'.");
                }
                continue;
            }
            // etapaOrigemId, e nao o id da etapa de edicao final: e por ele que o preview
            // e a exportacao acham as figuras da secao (FiguraService.listar).
            secoes.add(new SecaoArtigoDTO(
                    definicao.chave(),
                    definicao.nomeDaEtapa(),
                    enviada.etapaOrigemId(),
                    enviada.formato(),
                    enviada.conteudo()));
        }
        return new ArtigoMontadoDTO(jornadaId, List.copyOf(secoes));
    }

    private ArtigoMontadoDTO montarPelasEtapasDeOrigem(
            UUID jornadaId, int faseLimite, boolean exigirTodasAsSecoes) {
        List<SecaoArtigoDTO> secoes = new ArrayList<>();
        for (DefinicaoDeSecao definicao : secoesDoArtigo(faseLimite)) {
            EtapaDTO etapa = encontrarEtapaDeOrigem(definicao);
            Optional<SubmissaoDTO> submissao = submissaoFacade.obterValorDoMomento(jornadaId, etapa.id());
            if (submissao.isEmpty()) {
                if (exigirTodasAsSecoes) {
                    throw new SecaoObrigatoriaAusenteException(
                            "A secao obrigatoria '" + definicao.nomeDaEtapa() + "' ainda nao foi submetida.");
                }
                continue;
            }
            secoes.add(new SecaoArtigoDTO(
                    definicao.chave(),
                    definicao.nomeDaEtapa(),
                    etapa.id(),
                    submissao.get().formato(),
                    submissao.get().conteudo()));
        }
        return new ArtigoMontadoDTO(jornadaId, List.copyOf(secoes));
    }
}
