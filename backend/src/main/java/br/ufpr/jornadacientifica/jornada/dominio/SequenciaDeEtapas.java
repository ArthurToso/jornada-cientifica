package br.ufpr.jornadacientifica.jornada.dominio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A ordem em que o aluno percorre as etapas de UMA fase (RF25).
 *
 * Existe porque a regra de "qual etapa ja posso fazer" precisa valer nos dois lados: na
 * leitura (o detalhe da fase diz o que esta liberado e qual e a etapa atual) e na
 * escrita (o envio de submissao recusa etapa bloqueada). Se cada lado calculasse do seu
 * jeito, a tela mostraria um caminho que o servidor recusa.
 *
 * Classe de dominio pura: recebe os dados prontos, nao conhece repository nem Spring, e
 * por isso o teste dela e um JUnit sem contexto.
 *
 * REGRA DE LIBERACAO (JC0089): a etapa seguinte abre quando a anterior ja foi APROVADA
 * ao menos uma vez pelo professor. Decisao da reuniao de orientacao de 21/09/2026: o
 * aluno nao deve construir a etapa seguinte em cima de uma base que o professor ainda
 * vai pedir para revisar. Custo aceito: o aluno espera a avaliacao, que e humana e
 * assincrona. Antes (JC0075) bastava a anterior ter sido ENVIADA, justamente para ele nao
 * ficar dias sem poder escrever; a orientacao preferiu o contrario.
 *
 * Por que "aprovada ALGUMA VEZ", e nao "aprovada agora": o aluno pode reabrir uma etapa
 * aprovada (regra 3 do CLAUDE.md). Com "aprovada agora", reabrir a primeira travaria de
 * novo a segunda, em que ele ja estava trabalhando. Com "alguma vez" a regra continua
 * monotonica — etapa liberada nunca volta a travar.
 *
 * Protecao de quem avancou pela regra antiga: uma etapa que ja tem submissao continua
 * liberada, mesmo que a anterior nunca tenha sido aprovada. Sem isso, o aluno perderia
 * acesso a uma producao que ja entregou.
 *
 * A fase so CONCLUI com todas as obrigatorias aprovadas; essa regra e outra, e mora em
 * ProgressoEtapaService.
 */
public class SequenciaDeEtapas {

    private final List<Etapa> etapasOrdenadas;
    private final Map<UUID, ProgressoEtapa> progressoPorEtapa;

    private SequenciaDeEtapas(List<Etapa> etapasOrdenadas, Map<UUID, ProgressoEtapa> progressoPorEtapa) {
        this.etapasOrdenadas = etapasOrdenadas;
        this.progressoPorEtapa = progressoPorEtapa;
    }

    /**
     * Monta a sequencia de uma fase.
     *
     * etapasOrdenadas precisa vir ordenada por ordem crescente — e o que
     * EtapaRepository.findByFaseIdOrderByOrdem devolve. progressosDaJornada pode conter
     * progresso de etapas de outras fases; o que nao casar e simplesmente ignorado.
     */
    public static SequenciaDeEtapas de(List<Etapa> etapasOrdenadas, List<ProgressoEtapa> progressosDaJornada) {
        Map<UUID, ProgressoEtapa> progressoPorEtapa = new HashMap<>();
        for (ProgressoEtapa progresso : progressosDaJornada) {
            progressoPorEtapa.put(progresso.getEtapaId(), progresso);
        }
        return new SequenciaDeEtapas(etapasOrdenadas, progressoPorEtapa);
    }

    /**
     * Ausencia de linha de ProgressoEtapa significa NAO_INICIADA — a linha so nasce no
     * primeiro envio do aluno (criacao preguicosa, ver ProgressoEtapa).
     */
    public EstadoProgressoEtapa estadoDe(UUID etapaId) {
        ProgressoEtapa progresso = progressoPorEtapa.get(etapaId);
        if (progresso == null) {
            return EstadoProgressoEtapa.NAO_INICIADA;
        }
        return progresso.getEstado();
    }

    /** Sem linha de progresso, nunca houve aprovacao. */
    private boolean jaFoiAprovada(UUID etapaId) {
        ProgressoEtapa progresso = progressoPorEtapa.get(etapaId);
        if (progresso == null) {
            return false;
        }
        return progresso.jaFoiAprovadaAlgumaVez();
    }

    /**
     * O aluno ja pode trabalhar nesta etapa? A primeira da fase sempre esta liberada.
     *
     * Hoje toda etapa nasce obrigatoria (ver Etapa) e por isso a conta olha simplesmente
     * a etapa de ordem anterior. Quando existir etapa opcional, esta e a linha a
     * revisitar: uma etapa que o aluno tem o direito de pular nao pode travar a fase.
     */
    public boolean liberada(UUID etapaId) {
        int posicao = posicaoDe(etapaId);
        if (posicao == 0) {
            return true;
        }
        if (jaTemSubmissao(etapaId)) {
            return true;
        }
        Etapa anterior = etapasOrdenadas.get(posicao - 1);
        return jaFoiAprovada(anterior.getId());
    }

    /** Uma etapa que saiu de NAO_INICIADA ja recebeu pelo menos um envio. */
    private boolean jaTemSubmissao(UUID etapaId) {
        return estadoDe(etapaId) != EstadoProgressoEtapa.NAO_INICIADA;
    }

    /**
     * Em que etapa o aluno esta agora: a primeira, na ordem, que ainda nao foi aprovada.
     * Devolve null quando a fase nao tem etapa nenhuma ou quando todas ja foram
     * aprovadas — nos dois casos nao ha proximo passo dentro da fase.
     *
     * Etapa em REVISAO_NECESSARIA conta como nao aprovada e por isso volta a ser a
     * atual, mesmo que uma etapa posterior ja tenha sido enviada: corrigir o que o
     * professor apontou vem antes de seguir em frente.
     */
    public UUID etapaAtual() {
        for (Etapa etapa : etapasOrdenadas) {
            if (estadoDe(etapa.getId()) != EstadoProgressoEtapa.APROVADA) {
                return etapa.getId();
            }
        }
        return null;
    }

    /**
     * A fase esta completa NESTE MOMENTO: toda etapa obrigatoria dela esta APROVADA.
     *
     * E o criterio de "fase concluida" — o que decide o FaseConcluidaEvent (e portanto o
     * XP e o emblema da fase) e o rotulo CONCLUIDA na trilha. Ele oscila: quando o aluno
     * reabre uma etapa aprovada (regra 3), a fase deixa de estar completa e volta a
     * ficar quando o professor reaprova.
     *
     * Fase sem nenhuma etapa obrigatoria nao conta como concluida — senao uma fase
     * cadastrada sem etapa nasceria completa e daria emblema de graca. Hoje toda fase tem
     * etapa; a guarda fica para fase nova que entrar no catalogo antes do conteudo.
     */
    public boolean todasAsObrigatoriasAprovadas() {
        int obrigatorias = 0;
        for (Etapa etapa : etapasOrdenadas) {
            if (!etapa.isObrigatoria()) {
                continue;
            }
            obrigatorias++;
            if (estadoDe(etapa.getId()) != EstadoProgressoEtapa.APROVADA) {
                return false;
            }
        }
        return obrigatorias > 0;
    }

    /**
     * A fase ja esteve completa alguma vez: toda etapa obrigatoria dela ja foi aprovada
     * ao menos uma vez, mesmo que alguma esteja de volta em analise agora.
     *
     * Parece o metodo acima, mas responde outra pergunta, e a diferenca importa. Este
     * criterio e o do DESBLOQUEIO da fase seguinte (RF12), e ele precisa ser
     * irreversivel: quando o aluno reabre uma etapa ja aprovada — direito dele pela
     * regra 3 —, ele nao pode ser expulso de uma fase em que ja estava trabalhando.
     * Usar "aprovadas agora" aqui faria exatamente isso.
     */
    public boolean todasAsObrigatoriasJaAprovadas() {
        int obrigatorias = 0;
        for (Etapa etapa : etapasOrdenadas) {
            if (!etapa.isObrigatoria()) {
                continue;
            }
            obrigatorias++;
            if (!jaFoiAprovada(etapa.getId())) {
                return false;
            }
        }
        return obrigatorias > 0;
    }

    private int posicaoDe(UUID etapaId) {
        for (int posicao = 0; posicao < etapasOrdenadas.size(); posicao++) {
            if (etapasOrdenadas.get(posicao).getId().equals(etapaId)) {
                return posicao;
            }
        }
        throw new IllegalArgumentException("A etapa " + etapaId + " nao pertence a esta fase.");
    }

}
