package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.EdicaoFinalDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoEdicaoFinalDTO;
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
 * Monta o rascunho que o editor da edicao final abre (JC0066, RF86, ADR-014).
 *
 * Este servico so LE. O envio do artigo final passa pelo mesmo endpoint de submissao de
 * qualquer etapa, e e o modulo submissao que valida cada secao e cria a nova versao.
 */
@Service
public class EdicaoFinalService {

    private static final String TIPO_ARTIGO_FINAL = "ARTIGO_FINAL";

    private final JornadaFacade jornadaFacade;
    private final SubmissaoFacade submissaoFacade;
    private final MontagemArtigoService montagem;

    public EdicaoFinalService(
            JornadaFacade jornadaFacade, SubmissaoFacade submissaoFacade, MontagemArtigoService montagem) {
        this.jornadaFacade = jornadaFacade;
        this.submissaoFacade = submissaoFacade;
        this.montagem = montagem;
    }

    /**
     * Uma secao por item de MontagemArtigoService.secoesDoArtigo, na mesma ordem.
     *
     * Toda etapa de origem precisa ter ao menos uma submissao: sem ela, o botao
     * "Reimportar" nao teria o que trazer. Responde 409 (SECAO_OBRIGATORIA_AUSENTE)
     * dizendo qual falta.
     */
    @Transactional(readOnly = true)
    public EdicaoFinalDTO montarRascunho(UUID alunoId) {
        UUID jornadaId = jornadaFacade.obterOuIniciarJornada(alunoId).id();
        EtapaDTO etapaFinal = montagem.encontrarEtapaDoArtigoFinal()
                .orElseThrow(() -> new SecaoObrigatoriaAusenteException(
                        "A etapa de edicao final do artigo nao esta configurada."));

        Optional<SubmissaoDTO> ultima = submissaoFacade.obterMaisRecente(jornadaId, etapaFinal.id());
        List<SecaoDoArtigoFinalDTO> anteriores = lerSecoesAnteriores(ultima);

        List<SecaoEdicaoFinalDTO> secoes = new ArrayList<>();
        for (DefinicaoDeSecao definicao : montagem.secoesDoArtigo(5)) {
            secoes.add(montarSecao(jornadaId, definicao, anteriores));
        }

        Integer ultimaVersao = null;
        if (ultima.isPresent()) {
            ultimaVersao = ultima.get().numeroVersao();
        }
        return new EdicaoFinalDTO(etapaFinal.id(), ultimaVersao, List.copyOf(secoes));
    }

    /**
     * A ultima versao ENVIADA, e nao o valor do momento: se o aluno enviou uma versao nova
     * e ela esta em analise, ele continua editando a partir dela, e nao da aprovada antes.
     * Uma submissao antiga em TEXTO_RICO (antes da V47) nao tem secoes: e ignorada.
     */
    private List<SecaoDoArtigoFinalDTO> lerSecoesAnteriores(Optional<SubmissaoDTO> ultima) {
        if (ultima.isEmpty() || !TIPO_ARTIGO_FINAL.equals(ultima.get().formato())) {
            return List.of();
        }
        return submissaoFacade.lerSecoesDoArtigoFinal(ultima.get().conteudo());
    }

    private SecaoEdicaoFinalDTO montarSecao(
            UUID jornadaId, DefinicaoDeSecao definicao, List<SecaoDoArtigoFinalDTO> anteriores) {
        EtapaDTO origem = montagem.encontrarEtapaDeOrigem(definicao);
        // Regra 4 pela Facade: nenhuma linha aqui decide qual versao da origem vale.
        SubmissaoDTO valorDaOrigem = submissaoFacade.obterValorDoMomento(jornadaId, origem.id())
                .orElseThrow(() -> new SecaoObrigatoriaAusenteException(
                        "Envie a etapa " + definicao.nomeDaEtapa() + " antes de montar o artigo final."));

        String formato = valorDaOrigem.formato();
        String conteudo = valorDaOrigem.conteudo();
        SecaoDoArtigoFinalDTO anterior = MontagemArtigoService.procurarSecao(anteriores, definicao.chave());
        if (anterior != null) {
            formato = anterior.formato();
            conteudo = anterior.conteudo();
        }

        return new SecaoEdicaoFinalDTO(
                definicao.chave(),
                definicao.nomeDaEtapa(),
                origem.id(),
                formato,
                conteudo,
                valorDaOrigem.formato(),
                valorDaOrigem.conteudo(),
                origem.tamanhoMinimo(),
                origem.tamanhoMaximo());
    }
}
