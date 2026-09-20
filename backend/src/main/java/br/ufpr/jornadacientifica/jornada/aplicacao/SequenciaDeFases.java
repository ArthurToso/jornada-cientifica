package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.FaseNaTrilhaDTO;

import java.util.List;
import java.util.UUID;

/**
 * Em que fase o aluno esta agora, dentro da trilha inteira (RF11).
 *
 * E a irma, um nivel acima, de SequenciaDeEtapas.etapaAtual: uma diz em que etapa o aluno
 * esta dentro de uma fase, esta diz em que fase ele esta dentro da jornada. Nos dois casos
 * quem responde e o servidor, e a tela so le o id — se o dashboard refizesse a conta,
 * passariam a existir duas regras de progresso que podem divergir.
 *
 * REGRA: a fase atual e a de MAIOR ordem entre as desbloqueadas que ainda nao estao
 * concluidas.
 *
 * Maior, e nao menor, por causa da regra 3 do CLAUDE.md: o aluno pode reabrir uma etapa ja
 * aprovada, e isso tira a fase antiga de CONCLUIDA (ela volta a EM_ANDAMENTO). Com o
 * criterio de menor ordem, reabrir o titulo da Fase 1 jogaria o destaque do dashboard de
 * volta para a Fase 1, empurrando para tras um aluno que ja esta trabalhando na Fase 3. A
 * fase reaberta continua visivel na trilha com o estado dela; ela so nao rouba o
 * "Continuar".
 *
 * A entrada e o DTO da trilha, ja montado, e nao entidade: os dois dados que a regra usa
 * sao calculados por quem e dono deles — desbloqueada por DesbloqueioDeFases (RF12) e
 * estado por SequenciaDeEtapas. Recalcular qualquer um aqui criaria uma segunda versao da
 * mesma regra. Pelo mesmo motivo a classe mora em aplicacao, ao lado de DesbloqueioDeFases,
 * e nao em dominio.
 *
 * Classe pura: sem Spring, sem repository. O teste dela e um JUnit sem contexto.
 */
public class SequenciaDeFases {

    private static final String ESTADO_FASE_CONCLUIDA = "CONCLUIDA";

    private final List<FaseNaTrilhaDTO> fasesOrdenadas;

    private SequenciaDeFases(List<FaseNaTrilhaDTO> fasesOrdenadas) {
        this.fasesOrdenadas = fasesOrdenadas;
    }

    /**
     * Monta a sequencia a partir da trilha.
     *
     * fasesOrdenadas precisa vir ordenada por ordem crescente — e o que
     * FaseRepository.findAllByOrderByOrdem devolve e o que TrilhaService repassa.
     */
    public static SequenciaDeFases de(List<FaseNaTrilhaDTO> fasesOrdenadas) {
        return new SequenciaDeFases(fasesOrdenadas);
    }

    /**
     * A fase que o aluno retoma pelo dashboard, ou null quando nao ha nenhuma.
     *
     * Null acontece em dois casos: todas as fases desbloqueadas ja estao concluidas (o
     * aluno chegou ao fim do que esta aberto para ele) ou a trilha veio sem fase alguma.
     * Nos dois, o dashboard simplesmente nao oferece "Continuar".
     *
     * Percorre de tras para frente porque a resposta e a ultima que casa.
     */
    public UUID faseAtual() {
        for (int posicao = fasesOrdenadas.size() - 1; posicao >= 0; posicao--) {
            FaseNaTrilhaDTO fase = fasesOrdenadas.get(posicao);
            if (podeSerContinuada(fase)) {
                return fase.id();
            }
        }
        return null;
    }

    /** Fase bloqueada nao se continua, e fase concluida se revisita — nem uma nem outra. */
    private boolean podeSerContinuada(FaseNaTrilhaDTO fase) {
        if (!fase.desbloqueada()) {
            return false;
        }
        return !ESTADO_FASE_CONCLUIDA.equals(fase.estado());
    }

}
