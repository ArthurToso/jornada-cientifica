package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;

import java.util.UUID;

public record EtapaDTO(
        UUID id,
        UUID faseId,
        String nome,
        String tipoProducao,
        Integer tamanhoMinimo,
        Integer tamanhoMaximo,
        int xpConclusao) {

    public static EtapaDTO de(Etapa etapa) {
        return new EtapaDTO(
                etapa.getId(),
                etapa.getFaseId(),
                etapa.getNome(),
                etapa.getTipoProducao().name(),
                etapa.getTamanhoMinimo(),
                etapa.getTamanhoMaximo(),
                etapa.getXpConclusao());
    }
}
