/**
 * Turma, matricula e vinculo professor-aluno.
 *
 * E o modulo que sustenta a regra 6 do CLAUDE.md ("professor so avalia alunos das
 * turmas dele"). Depende so de {@code identidade}; nenhum outro modulo pode ser
 * importado daqui, sob pena de fechar um ciclo no grafo de beans — ver ADR-006.
 */
package br.ufpr.jornadacientifica.turma;
