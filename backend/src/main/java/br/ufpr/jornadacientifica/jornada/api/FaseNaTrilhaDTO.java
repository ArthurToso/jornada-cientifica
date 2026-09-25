package br.ufpr.jornadacientifica.jornada.api;

import java.util.List;
import java.util.UUID;

/**
 * Uma fase na visao de trilha do aluno.
 *
 * desbloqueada: a Fase 1 sempre; as demais quando todas as etapas obrigatorias da
 * anterior ja foram aprovadas alguma vez (DesbloqueioDeFases). Nunca volta a false.
 *
 * estado: NAO_INICIADA, EM_ANDAMENTO ou CONCLUIDA, calculado agora. Diferente de
 * desbloqueada, CONCLUIDA pode voltar a EM_ANDAMENTO: basta o aluno reenviar uma etapa
 * aprovada (regra 3). E o que o frontend usa para oferecer "Revisitar" (RF49).
 *
 * etapas: nome e estado de cada etapa, em ordem, para o card da fase no dashboard.
 * Vazia quando a fase esta bloqueada — pelo mesmo motivo que o detalhe da fase recusa
 * fase fechada: o aluno so ve o que tem na fase depois que ela abre.
 */
public record FaseNaTrilhaDTO(
        UUID id,
        int ordem,
        String nome,
        String descricao,
        int tempoEstimadoMinutos,
        int xpConclusao,
        boolean desbloqueada,
        String estado,
        int totalEtapas,
        int etapasAprovadas,
        List<EtapaNaTrilhaDTO> etapas) {
}
