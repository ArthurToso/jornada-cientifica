package br.ufpr.jornadacientifica.identidade.api;

/**
 * O curso do aluno, para a afiliacao do artigo. Sem universidade desde 24/10/2026: so
 * alunos da UFPR usam a plataforma, e a afiliacao e fixa no modulo artigo.
 */
public record PerfilAcademicoDTO(String curso) {
}
