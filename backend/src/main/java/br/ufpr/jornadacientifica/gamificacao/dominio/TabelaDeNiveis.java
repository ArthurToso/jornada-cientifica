package br.ufpr.jornadacientifica.gamificacao.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A escada de niveis carregada do banco, em memoria, pronta para responder perguntas.
 *
 * Existe como classe separada de {@link Nivel} porque as regras interessantes sao
 * sobre o CONJUNTO ("em que nivel estou com 210 XP?", "quanto falta para o proximo?"),
 * e nao sobre um degrau isolado. Sem ela essas contas escorreriam para o service, que
 * so pode ser testado com mock de repositorio; aqui elas sao testaveis com uma lista
 * escrita a mao, sem Spring.
 *
 * Nao e entidade JPA e nao tem tabela: e montada a partir do que o NivelRepository
 * trouxe.
 */
public class TabelaDeNiveis {

    private final List<Nivel> niveisEmOrdem;

    /**
     * @param niveisEmOrdem niveis ordenados por numero crescente. A migration V11
     *                      garante numero e xpMinimo unicos e crescentes juntos.
     */
    public TabelaDeNiveis(List<Nivel> niveisEmOrdem) {
        if (niveisEmOrdem == null || niveisEmOrdem.isEmpty()) {
            throw new IllegalArgumentException(
                    "A tabela de niveis esta vazia. A migration V11 semeia os cinco niveis — "
                            + "se ela nao rodou, nao ha como posicionar o aluno.");
        }
        this.niveisEmOrdem = List.copyOf(niveisEmOrdem);
    }

    /**
     * O nivel de quem tem esse tanto de XP: o ultimo degrau cujo xpMinimo cabe no
     * total. Varre do fim para o comeco e para no primeiro que serve.
     */
    public Nivel nivelDe(int xpTotal) {
        for (int i = niveisEmOrdem.size() - 1; i >= 0; i--) {
            Nivel candidato = niveisEmOrdem.get(i);
            if (xpTotal >= candidato.getXpMinimo()) {
                return candidato;
            }
        }
        return niveisEmOrdem.get(0);
    }

    /** O degrau seguinte, ou vazio quando o aluno ja esta no ultimo. */
    public Optional<Nivel> proximoDepoisDe(int numeroDoNivel) {
        for (Nivel nivel : niveisEmOrdem) {
            if (nivel.getNumero() > numeroDoNivel) {
                return Optional.of(nivel);
            }
        }
        return Optional.empty();
    }

    /**
     * Os niveis atravessados por uma subida, do primeiro depois do antigo ate o novo,
     * inclusive. Um unico credito de XP pode pular mais de um degrau — cada um deles
     * rende a sua notificacao (RF36).
     */
    public List<Nivel> niveisAlcancadosEntre(int numeroAnterior, int numeroAtual) {
        List<Nivel> alcancados = new ArrayList<>();
        for (Nivel nivel : niveisEmOrdem) {
            if (nivel.getNumero() > numeroAnterior && nivel.getNumero() <= numeroAtual) {
                alcancados.add(nivel);
            }
        }
        return alcancados;
    }

    public Nivel primeiroNivel() {
        return niveisEmOrdem.get(0);
    }
}
