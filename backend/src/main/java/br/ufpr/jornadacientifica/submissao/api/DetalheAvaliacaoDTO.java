package br.ufpr.jornadacientifica.submissao.api;

import java.util.List;
import java.util.UUID;

/**
 * O que o professor ve ao abrir uma submissao para avaliar: a submissao em questao,
 * quem enviou, e todo o historico do aluno naquela etapa (para ele julgar a evolucao,
 * nao so a tentativa isolada).
 *
 * ehAVersaoMaisRecente = false significa que o aluno reenviou depois desta versao; o
 * POST de feedback nessa submissao vai ser recusado com 409.
 */
public record DetalheAvaliacaoDTO(
        UUID submissaoId,
        UUID etapaId,
        String etapaNome,
        String alunoNome,
        /** Para o avatar do aluno na conversa (foto de perfil, JC0064). */
        UUID alunoId,
        boolean ehAVersaoMaisRecente,
        SubmissaoNoHistoricoDTO submissao,
        List<SubmissaoNoHistoricoDTO> historico) {
}
