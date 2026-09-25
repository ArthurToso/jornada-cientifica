package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Ponto UNICO de verificacao "este professor pode avaliar este aluno" — a regra 6 do
 * CLAUDE.md.
 *
 * Ate a Fase 2 este metodo retornava {@code true} sempre, com a simplificacao
 * documentada aqui e no ADR-003, 3.b. Com o modulo {@code turma} de pe, ele pergunta
 * a TurmaFacade: o aluno precisa ter matricula ATIVA em alguma turma deste professor.
 *
 * Continua nao sendo interface: existe uma implementacao so, e criar abstracao antes
 * de ter dois casos concretos so esconderia a regra (secao 11 do CLAUDE.md).
 */
@Component
public class VerificacaoVinculoProfessorAluno {

    private final TurmaFacade turmaFacade;

    public VerificacaoVinculoProfessorAluno(TurmaFacade turmaFacade) {
        this.turmaFacade = turmaFacade;
    }

    public boolean professorPodeAvaliarAluno(UUID professorId, UUID alunoId) {
        return turmaFacade.professorEnsinaAluno(professorId, alunoId);
    }

    /**
     * A mesma regra virada do avesso: em vez de perguntar por um aluno, devolve todos
     * os que este professor avalia. Existe porque a fila de avaliacao precisa filtrar
     * uma lista inteira, e perguntar um por um seria uma consulta por item da fila.
     *
     * Fica aqui, e nao em AvaliacaoService chamando a TurmaFacade direto, para este
     * continuar sendo o unico arquivo de {@code submissao} que conhece {@code turma}.
     */
    public List<UUID> alunosQueEsteProfessorAvalia(UUID professorId) {
        return turmaFacade.listarAlunosDoProfessor(professorId);
    }

    /** Quem avalia este aluno hoje; vazio sem turma ativa. E a quem avisar de uma entrega (RF80). */
    public Optional<UUID> professorQueAvalia(UUID alunoId) {
        return turmaFacade.professorDoAluno(alunoId);
    }
}
