package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.CatalogoDeEmblemasService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * O nome da medalha de cada fase, editado pelo professor (RF90, JC0130).
 *
 * Rota propria, e nao junto do nome da fase em /professor/fases/{id}/nomes: o emblema
 * e da gamificacao, e uma rota unica obrigaria o modulo jornada a chamar a gamificacao,
 * que nenhum modulo importa (ADR-005). A tela faz as duas chamadas.
 */
@RestController
@RequestMapping("/api/professor/emblemas")
@PreAuthorize("hasRole('PROFESSOR')")
public class ProfessorEmblemaController {

    private final CatalogoDeEmblemasService catalogoDeEmblemasService;

    public ProfessorEmblemaController(CatalogoDeEmblemasService catalogoDeEmblemasService) {
        this.catalogoDeEmblemasService = catalogoDeEmblemasService;
    }

    /** As medalhas das fases, com o nome atual. RF90. */
    @GetMapping
    public List<EmblemaDoCatalogoDTO> listar() {
        return catalogoDeEmblemasService.listar();
    }

    /** Troca o nome da medalha da fase de tal ordem. Qualquer professor pode. RF90. */
    @PutMapping("/fase/{faseOrdem}")
    public EmblemaDoCatalogoDTO renomear(
            @PathVariable int faseOrdem, @Valid @RequestBody NomeDoEmblemaRequest requisicao) {
        return catalogoDeEmblemasService.renomear(faseOrdem, requisicao.nome());
    }
}
