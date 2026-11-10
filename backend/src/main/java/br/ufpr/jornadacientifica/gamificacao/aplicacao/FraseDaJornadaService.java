package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.PosicaoDaFraseDTO;
import br.ufpr.jornadacientifica.gamificacao.api.TrechoDaFraseDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.TrechoDaFrase;
import br.ufpr.jornadacientifica.gamificacao.infra.CreditoXpRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.TrechoDaFraseRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Frase da jornada (RF89, ADR-016): o professor cadastra um trecho por fase, e o aluno
 * ganha o trecho de cada fase que conclui.
 *
 * "Ganhou o trecho" = "ja concluiu a fase alguma vez" = existe credito de XP com origem
 * FASE para aquela fase. Esse credito e gravado pelo OuvinteDeFaseConcluida (mesmo com XP
 * zero) e nunca e apagado. Duas regras saem disso sem codigo extra:
 * - reabrir uma etapa aprovada nao tira o trecho (regra 3 do CLAUDE.md): o credito fica;
 * - o aluno ve sempre o texto atual: nada e copiado para ele (decisao de 10/11/2026).
 */
@Service
public class FraseDaJornadaService {

    private final TrechoDaFraseRepository trechoRepository;
    private final CreditoXpRepository creditoXpRepository;
    private final JornadaFacade jornadaFacade;

    public FraseDaJornadaService(
            TrechoDaFraseRepository trechoRepository,
            CreditoXpRepository creditoXpRepository,
            JornadaFacade jornadaFacade) {
        this.trechoRepository = trechoRepository;
        this.creditoXpRepository = creditoXpRepository;
        this.jornadaFacade = jornadaFacade;
    }

    /** As fases na ordem, cada uma com o trecho dela ou nulo. */
    @Transactional(readOnly = true)
    public List<TrechoDaFraseDTO> listarParaProfessor() {
        List<TrechoDaFraseDTO> resultado = new ArrayList<>();
        for (FaseResumoDTO fase : jornadaFacade.listarResumosDasFases()) {
            String texto = textoDaFase(fase.id());
            resultado.add(new TrechoDaFraseDTO(fase.id(), fase.ordem(), fase.nome(), texto));
        }
        return resultado;
    }

    /**
     * Cria ou troca o trecho da fase. Qualquer professor pode: a frase e uma so, para
     * todos os alunos (decisao de 10/11/2026).
     *
     * Na troca nao ha save(): o trecho foi carregado nesta transacao e o JPA grava a
     * mudanca no commit (dirty checking).
     */
    @Transactional
    public TrechoDaFraseDTO salvar(UUID faseId, String texto) {
        FaseResumoDTO fase = exigirFase(faseId);
        Optional<TrechoDaFrase> existente = trechoRepository.findByFaseId(faseId);
        TrechoDaFrase trecho;
        if (existente.isPresent()) {
            trecho = existente.get();
            trecho.trocarTexto(texto);
        } else {
            trecho = new TrechoDaFrase(faseId, texto);
            gravarNovo(trecho);
        }
        return new TrechoDaFraseDTO(fase.id(), fase.ordem(), fase.nome(), trecho.getTexto());
    }

    /** Deixa a fase sem trecho. Remover de uma fase que ja nao tem e permitido (nada muda). */
    @Transactional
    public void remover(UUID faseId) {
        exigirFase(faseId);
        Optional<TrechoDaFrase> existente = trechoRepository.findByFaseId(faseId);
        if (existente.isPresent()) {
            trechoRepository.delete(existente.get());
        }
    }

    /**
     * As posicoes da frase do aluno. O texto so vai nas fases que ele ja conquistou: a
     * resposta nao entrega o que ainda falta.
     *
     * Nao e readOnly porque obterOuIniciarJornada cria a jornada no primeiro acesso,
     * como em ConquistasService.
     */
    @Transactional
    public List<PosicaoDaFraseDTO> obterDoAluno(UUID alunoId) {
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(alunoId);
        List<PosicaoDaFraseDTO> resultado = new ArrayList<>();
        for (FaseResumoDTO fase : jornadaFacade.listarResumosDasFases()) {
            boolean conquistada = creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(
                    jornada.id(), OrigemDoXp.FASE, fase.id());
            String texto = null;
            if (conquistada) {
                texto = textoDaFase(fase.id());
            }
            resultado.add(new PosicaoDaFraseDTO(fase.id(), fase.ordem(), conquistada, texto));
        }
        return resultado;
    }

    private String textoDaFase(UUID faseId) {
        Optional<TrechoDaFrase> trecho = trechoRepository.findByFaseId(faseId);
        if (trecho.isEmpty()) {
            return null;
        }
        return trecho.get().getTexto();
    }

    /**
     * Armadilha: dois professores salvando a MESMA fase sem trecho ao mesmo tempo. Os dois
     * leem "nao existe" e os dois tentam inserir; a UNIQUE (fase_id) da V50 barra o
     * segundo. O saveAndFlush faz o INSERT agora, dentro do try, em vez de no commit
     * (fora do alcance deste catch) — e o segundo recebe 409 em vez de 500.
     */
    private void gravarNovo(TrechoDaFrase trecho) {
        try {
            trechoRepository.saveAndFlush(trecho);
        } catch (DataIntegrityViolationException e) {
            throw new ConflitoDeEstadoException(
                    "Outro professor acabou de salvar o trecho desta fase. Recarregue a tela e tente de novo.");
        }
    }

    /** A fase mora em jornada: quem confere que ela existe e a JornadaFacade. 404 se nao. */
    private FaseResumoDTO exigirFase(UUID faseId) {
        Optional<FaseResumoDTO> fase = jornadaFacade.obterResumoDaFase(faseId);
        if (fase.isEmpty()) {
            throw new RecursoNaoEncontradoException("Fase nao encontrada.");
        }
        return fase.get();
    }
}
