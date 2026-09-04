package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;

import java.util.UUID;

/**
 * Principal colocado no {@code SecurityContext} apos a validacao do JWT da requisicao.
 */
public record UsuarioAutenticado(UUID id, String emailInstitucional, Papel papel) {

    /**
     * Existe para que os outros modulos nao precisem importar
     * {@code identidade.dominio.Papel} so para comparar um papel — isso cruzaria a
     * fronteira de modulo (secao 5 do CLAUDE.md).
     *
     * A maioria das telas resolve papel por {@code @PreAuthorize("hasRole(...)")}, que
     * nao precisa disso. Este metodo serve o caso em que o papel muda a resposta em vez
     * de liberar ou barrar a chamada inteira — hoje, o download de arquivo, onde aluno
     * e professor entram pelo mesmo endpoint com alcances diferentes.
     */
    public boolean ehProfessor() {
        return papel == Papel.PROFESSOR;
    }
}
