package br.ufpr.jornadacientifica.artigo;

import br.ufpr.jornadacientifica.artigo.aplicacao.ReferenciaBibliograficaService;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArtigoFacadeTest {
    @Test
    void recusaReferenciaQueNaoPertenceAoAluno() {
        UUID alunoId = UUID.randomUUID();
        UUID propria = UUID.randomUUID();
        UUID deOutroAluno = UUID.randomUUID();
        ReferenciaBibliograficaService referencias = mock(ReferenciaBibliograficaService.class);
        ReferenciaBibliograficaDTO referencia = mock(ReferenciaBibliograficaDTO.class);
        when(referencia.id()).thenReturn(propria);
        when(referencias.listar(alunoId)).thenReturn(List.of(referencia));

        assertThatThrownBy(() -> new ArtigoFacade(referencias)
                .validarReferencias(alunoId, Set.of(propria, deOutroAluno)))
                .isInstanceOf(RequisicaoInvalidaException.class);
    }
}
