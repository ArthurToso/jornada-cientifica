package br.ufpr.jornadacientifica.turma.api;

import java.time.Instant;
import java.util.UUID;

/** Uma turma na lista do professor, com quantos alunos ela tem matriculados hoje. */
public record TurmaDTO(
        UUID id, String nome, String codigo, String periodo, int quantidadeDeAlunos, Instant criadaEm) {
}
