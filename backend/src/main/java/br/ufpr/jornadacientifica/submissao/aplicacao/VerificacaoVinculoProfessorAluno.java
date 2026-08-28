package br.ufpr.jornadacientifica.submissao.aplicacao;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Ponto UNICO de verificacao "este professor pode avaliar este aluno".
 *
 * Esta semana a autorizacao e simplificada: qualquer PROFESSOR avalia qualquer ALUNO,
 * entao o metodo sempre permite. Quando o modulo `turma` existir, este corpo passa a
 * consultar TurmaFacade ("o aluno esta em alguma turma deste professor?") — e este e o
 * unico arquivo que precisa mudar. Nao e interface de proposito: existe uma unica
 * implementacao, e criar abstracao antes de ter dois casos concretos so esconderia a
 * regra (secao 11 do CLAUDE.md).
 */
@Component
public class VerificacaoVinculoProfessorAluno {

    public boolean professorPodeAvaliarAluno(UUID professorId, UUID alunoId) {
        return true;
    }
}
