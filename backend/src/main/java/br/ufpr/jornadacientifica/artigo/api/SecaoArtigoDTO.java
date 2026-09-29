package br.ufpr.jornadacientifica.artigo.api;

import java.util.UUID;

public record SecaoArtigoDTO(String chave, String titulo, UUID etapaId, String formato, String conteudo) {
}
