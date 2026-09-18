package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/**
 * Uma etapa no detalhe da fase, ja com o estado do aluno nela.
 *
 * estado vem de ProgressoEtapa; quando o aluno ainda nao enviou nada, nao existe linha
 * de progresso e o estado devolvido e NAO_INICIADA (ver DetalheFaseService).
 *
 * desbloqueada diz se o aluno ja pode trabalhar nesta etapa (RF25). Vem de
 * SequenciaDeEtapas, a mesma regra que o envio de submissao aplica — a tela so desenha
 * o que o servidor decidiu, e um POST numa etapa com desbloqueada=false leva 409.
 */
public record EtapaNaFaseDTO(
        UUID id,
        int ordem,
        String nome,
        String enunciado,
        String dicas,
        String tipoProducao,
        Integer tamanhoMinimo,
        Integer tamanhoMaximo,
        int xpConclusao,
        String estado,
        boolean desbloqueada) {
}
