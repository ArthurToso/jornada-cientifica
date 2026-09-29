package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Ordena as fontes pela primeira citação, mantendo uma entrada por identificador. */
final class CitacoesArtigo {
    private CitacoesArtigo() { }

    static List<ReferenciaBibliograficaDTO> selecionar(
            ArtigoMontadoDTO artigo, List<ReferenciaBibliograficaDTO> cadastradas, ObjectMapper mapper) {
        Map<UUID, ReferenciaBibliograficaDTO> porId = new HashMap<>();
        for (ReferenciaBibliograficaDTO referencia : cadastradas) {
            porId.put(referencia.id(), referencia);
        }
        LinkedHashSet<UUID> ids = new LinkedHashSet<>();
        for (SecaoArtigoDTO secao : artigo.secoes()) {
            if (!"TEXTO_RICO".equals(secao.formato())) continue;
            try {
                JsonNode delta = mapper.readTree(secao.conteudo());
                for (JsonNode operacao : delta.path("ops")) {
                    JsonNode citacao = operacao.path("attributes").path("citacao");
                    if (!citacao.isMissingNode()) ids.add(UUID.fromString(citacao.asText()));
                }
            } catch (JsonProcessingException | IllegalArgumentException ex) {
                throw new IllegalStateException("Uma seção do artigo contém citação inválida.", ex);
            }
        }
        List<ReferenciaBibliograficaDTO> resultado = new ArrayList<>();
        for (UUID id : ids) {
            ReferenciaBibliograficaDTO referencia = porId.get(id);
            if (referencia == null) {
                throw new IllegalStateException("O artigo cita uma referência indisponível para este aluno.");
            }
            resultado.add(referencia);
        }
        return List.copyOf(resultado);
    }
}
