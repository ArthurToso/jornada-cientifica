package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.UUID;

/**
 * Uma fase na visao do professor: o catalogo mais a orientacao que ele publicou.
 *
 * Nao traz estado nem progresso, ao contrario de {@link FaseNaTrilhaDTO}: esses
 * campos so existem em relacao a um aluno, e aqui nao ha aluno nenhum no contexto.
 *
 * orientacaoTexto, anexo e orientacaoAtualizadaEm sao nulos enquanto o professor nao
 * tiver publicado a orientacao dessa fase.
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
        ArquivoDTO anexo,
        Instant orientacaoAtualizadaEm) {
}
