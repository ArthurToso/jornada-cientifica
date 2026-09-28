package br.ufpr.jornadacientifica.biblioteca.api;

import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;

import java.util.List;

public record OpcoesBibliotecaDTO(List<FaseResumoDTO> fases, List<String> categorias) {
}
