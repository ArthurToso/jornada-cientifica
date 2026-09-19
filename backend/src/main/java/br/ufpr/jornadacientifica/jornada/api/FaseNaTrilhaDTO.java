package br.ufpr.jornadacientifica.jornada.api;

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
        int etapasAprovadas) {
}
