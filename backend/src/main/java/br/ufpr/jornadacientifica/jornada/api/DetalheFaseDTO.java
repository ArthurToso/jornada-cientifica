package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.util.List;
import java.util.UUID;

/**
 * Detalhe de uma fase para o aluno: orientacao do professor (com o anexo, se houver),
 * etapas com o estado de cada uma e o progresso agregado.
 *
 * orientacaoTexto e nulo quando o professor ainda nao publicou a orientacao, e
 * anexos vem vazia. Cada anexo traz so o metadado — o conteudo vem de
 * GET /api/arquivos/{id}.
 *
 * etapaAtualId diz em qual etapa o aluno esta agora (RF25) e e o que a tela usa para
 * decidir para onde o botao de acao leva. E nulo quando a fase nao tem etapa cadastrada
 * ou quando todas ja foram aprovadas — nos dois casos nao ha proximo passo aqui dentro.
 * Quem calcula e SequenciaDeEtapas; a tela nao refaz essa conta.
 */
public record DetalheFaseDTO(
        UUID id,
        int ordem,
        String nome,
        String descricao,
        int tempoEstimadoMinutos,
        int xpConclusao,
        boolean desbloqueada,
        String orientacaoTexto,
        List<ArquivoDTO> anexos,
        List<EtapaNaFaseDTO> etapas,
        int totalEtapas,
        int etapasAprovadas,
        UUID etapaAtualId) {
}
