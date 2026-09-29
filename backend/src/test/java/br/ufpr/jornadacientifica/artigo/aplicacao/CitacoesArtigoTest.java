package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CitacoesArtigoTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final UUID primeira = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID segunda = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void repeteNumeroSemDuplicarReferenciaEIgnoraFontesNaoCitadas() {
        ArtigoMontadoDTO artigo = new ArtigoMontadoDTO(UUID.randomUUID(), List.of(
                secao("Um " + primeira + " e " + segunda), secao("Outro " + primeira)));

        List<ReferenciaBibliograficaDTO> citadas = CitacoesArtigo.selecionar(
                artigo, List.of(referencia(segunda), referencia(primeira), referencia(UUID.randomUUID())), mapper);

        assertThat(citadas).extracting(ReferenciaBibliograficaDTO::id).containsExactly(primeira, segunda);
    }

    @Test
    void recusaReferenciaDeOutroAlunoOuRemovida() {
        ArtigoMontadoDTO artigo = new ArtigoMontadoDTO(UUID.randomUUID(), List.of(secao(primeira.toString())));
        assertThatThrownBy(() -> CitacoesArtigo.selecionar(artigo, List.of(), mapper))
                .isInstanceOf(IllegalStateException.class);
    }

    private SecaoArtigoDTO secao(String ids) {
        StringBuilder delta = new StringBuilder("{\"ops\":[");
        for (String parte : ids.split(" ")) {
            if (parte.length() == 36) {
                delta.append("{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"")
                        .append(parte).append("\"}},");
            }
        }
        delta.append("{\"insert\":\"\\n\"}]}");
        return new SecaoArtigoDTO("corpo", "Corpo", UUID.randomUUID(), "TEXTO_RICO", delta.toString());
    }

    private ReferenciaBibliograficaDTO referencia(UUID id) {
        return new ReferenciaBibliograficaDTO(id, "Título", "Autor", 2026, null, null, null, Instant.now(), null, null);
    }
}
