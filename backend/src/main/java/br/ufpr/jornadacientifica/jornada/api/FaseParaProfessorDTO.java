package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Uma fase na visao do professor: o catalogo mais a orientacao que ele publicou.
 *
 * Nao traz estado nem progresso, ao contrario de {@link FaseNaTrilhaDTO}: esses
 * campos so existem em relacao a um aluno, e aqui nao ha aluno nenhum no contexto.
 *
 * orientacaoTexto e orientacaoAtualizadaEm sao nulos enquanto o professor nao tiver
 * publicado a orientacao dessa fase; anexos, nesse caso, vem lista vazia.
 */
public record FaseParaProfessorDTO(
        UUID id,
        int ordem,
        String nome,
        String descricao,
        int tempoEstimadoMinutos,
        int xpConclusao,
        int totalEtapas,
        String orientacaoTexto,
        List<ArquivoDTO> anexos,
        Instant orientacaoAtualizadaEm,
        List<EtapaDoCatalogoDTO> etapas) {
}
