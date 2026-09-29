package br.ufpr.jornadacientifica.artigo;

import br.ufpr.jornadacientifica.artigo.aplicacao.ReferenciaBibliograficaService;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Ponto público para validar referências citadas antes de gravar uma submissão. */
@Component
public class ArtigoFacade {
    private final ReferenciaBibliograficaService referencias;

    public ArtigoFacade(ReferenciaBibliograficaService referencias) {
        this.referencias = referencias;
    }

    public void validarReferencias(UUID alunoId, Set<UUID> citadas) {
        if (citadas.isEmpty()) return;
        Set<UUID> cadastradas = new HashSet<>();
        for (ReferenciaBibliograficaDTO referencia : referencias.listar(alunoId)) {
            cadastradas.add(referencia.id());
        }
        if (!cadastradas.containsAll(citadas)) {
            throw new RequisicaoInvalidaException("Uma citação usa referência indisponível para este aluno.");
        }
    }
}
