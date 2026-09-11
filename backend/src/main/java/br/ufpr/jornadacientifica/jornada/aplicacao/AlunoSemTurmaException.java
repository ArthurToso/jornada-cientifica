package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;

/**
 * O aluno nao tem matricula ativa, entao nao tem jornada (ADR-006, secao 5).
 *
 * Responde 409 como qualquer conflito de estado, mas carrega o codigo
 * {@code ALUNO_SEM_TURMA} — e por ele que o frontend reconhece este caso especifico e
 * leva o aluno para a tela que explica o que fazer, em vez de mostrar o erro generico.
 *
 * Alcanca mais rotas do que parece: obterOuIniciarJornada e a porta de entrada da
 * trilha, do detalhe de fase, dos envios de submissao e das conquistas.
 */
public class AlunoSemTurmaException extends ConflitoDeEstadoException {

    public static final String CODIGO = "ALUNO_SEM_TURMA";

    public AlunoSemTurmaException(String mensagem) {
        super(mensagem, CODIGO);
    }
}
