package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.NovaReferenciaBibliograficaRequest;
import br.ufpr.jornadacientifica.artigo.dominio.ReferenciaBibliografica;
import br.ufpr.jornadacientifica.artigo.infra.ReferenciaBibliograficaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReferenciaBibliograficaServiceTest {
    @Test
    void cadastraEListaReferenciasDoAluno() {
        UUID alunoId = UUID.randomUUID();
        ReferenciaBibliograficaRepository repository = mock(ReferenciaBibliograficaRepository.class);
        NovaReferenciaBibliograficaRequest request = new NovaReferenciaBibliograficaRequest(
                " Artigo sobre escrita ", "Ana Silva", 2026, "Revista TCC", null, UUID.randomUUID(), null, null);
        ReferenciaBibliografica referencia = new ReferenciaBibliografica(alunoId, request);
        when(repository.save(any())).thenReturn(referencia);
        when(repository.findByAlunoIdOrderByCriadoEmAsc(alunoId)).thenReturn(List.of(referencia));

        ReferenciaBibliograficaService service = new ReferenciaBibliograficaService(repository);

        assertThat(service.cadastrar(alunoId, request).titulo()).isEqualTo("Artigo sobre escrita");
        assertThat(service.listar(alunoId)).hasSize(1);
    }
}
