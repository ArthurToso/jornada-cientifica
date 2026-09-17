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
 * REGRA DE LIBERACAO: a etapa seguinte abre quando a anterior ja foi ENVIADA ao menos
 * uma vez, e nao quando ela foi aprovada. O fluxo de avaliacao e assincrono e humano —
 * travar o aluno ate o professor responder deixaria ele dias sem poder escrever. A fase
 * so CONCLUI com todas as obrigatorias aprovadas, e essa regra e outra, mora em
 * ProgressoEtapaService.
 *
 * Consequencia util: a regra e monotonica. Uma etapa que saiu de NAO_INICIADA nunca
 * volta pra la, entao etapa liberada nunca volta a travar — nem quando o aluno reabre
 * uma etapa ja aprovada (regra 3 do CLAUDE.md).
 */
public class SequenciaDeEtapas {

    private final List<Etapa> etapasOrdenadas;
    private final Map<UUID, EstadoProgressoEtapa> estadoPorEtapa;

    private SequenciaDeEtapas(List<Etapa> etapasOrdenadas, Map<UUID, EstadoProgressoEtapa> estadoPorEtapa) {
        this.etapasOrdenadas = etapasOrdenadas;
        this.estadoPorEtapa = estadoPorEtapa;
    }

    /**
     * Monta a sequencia de uma fase.
     *
     * etapasOrdenadas precisa vir ordenada por ordem crescente — e o que
     * EtapaRepository.findByFaseIdOrderByOrdem devolve. progressosDaJornada pode conter
     * progresso de etapas de outras fases; o que nao casar e simplesmente ignorado.
     */
    public static SequenciaDeEtapas de(List<Etapa> etapasOrdenadas, List<ProgressoEtapa> progressosDaJornada) {
        Map<UUID, EstadoProgressoEtapa> estadoPorEtapa = new HashMap<>();
        for (ProgressoEtapa progresso : progressosDaJornada) {
            estadoPorEtapa.put(progresso.getEtapaId(), progresso.getEstado());
        }
        return new SequenciaDeEtapas(etapasOrdenadas, estadoPorEtapa);
    }

    /**
     * Ausencia de linha de ProgressoEtapa significa NAO_INICIADA — a linha so nasce no
     * primeiro envio do aluno (criacao preguicosa, ver ProgressoEtapa).
     */
    public EstadoProgressoEtapa estadoDe(UUID etapaId) {
        EstadoProgressoEtapa estado = estadoPorEtapa.get(etapaId);
        if (estado == null) {
            return EstadoProgressoEtapa.NAO_INICIADA;
        }
        return estado;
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
        Etapa anterior = etapasOrdenadas.get(posicao - 1);
        return estadoDe(anterior.getId()) != EstadoProgressoEtapa.NAO_INICIADA;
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

    private int posicaoDe(UUID etapaId) {
        for (int posicao = 0; posicao < etapasOrdenadas.size(); posicao++) {
            if (etapasOrdenadas.get(posicao).getId().equals(etapaId)) {
                return posicao;
            }
        }
        throw new IllegalArgumentException("A etapa " + etapaId + " nao pertence a esta fase.");
    }

}
