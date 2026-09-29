package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.NovaReferenciaBibliograficaRequest;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.artigo.dominio.ReferenciaBibliografica;
import br.ufpr.jornadacientifica.artigo.infra.ReferenciaBibliograficaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReferenciaBibliograficaService {
    private final ReferenciaBibliograficaRepository repository;

    public ReferenciaBibliograficaService(ReferenciaBibliograficaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ReferenciaBibliograficaDTO cadastrar(UUID alunoId, NovaReferenciaBibliograficaRequest request) {
        return toDto(repository.save(new ReferenciaBibliografica(alunoId, request)));
    }

    @Transactional(readOnly = true)
    public List<ReferenciaBibliograficaDTO> listar(UUID alunoId) {
        List<ReferenciaBibliograficaDTO> resultado = new ArrayList<>();
        for (ReferenciaBibliografica referencia : repository.findByAlunoIdOrderByCriadoEmAsc(alunoId)) {
            resultado.add(toDto(referencia));
        }
        return resultado;
    }

    private ReferenciaBibliograficaDTO toDto(ReferenciaBibliografica referencia) {
        return new ReferenciaBibliograficaDTO(referencia.getId(), referencia.getTitulo(), referencia.getAutores(),
                referencia.getAno(), referencia.getVeiculo(), referencia.getDoi(), referencia.getArquivoId(), referencia.getCriadoEm(),
                referencia.getTipo(), referencia.getUrl());
    }
}
