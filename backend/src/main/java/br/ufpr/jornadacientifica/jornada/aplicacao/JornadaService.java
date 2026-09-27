package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class JornadaService {

    private final JornadaRepository jornadaRepository;
    private final TurmaFacade turmaFacade;

    public JornadaService(JornadaRepository jornadaRepository, TurmaFacade turmaFacade) {
        this.jornadaRepository = jornadaRepository;
        this.turmaFacade = turmaFacade;
    }

    /**
     * Busca a jornada do aluno ou cria uma nova se for a primeira interacao dele.
     * Criacao preguicosa: nao existe evento de "usuario criado" em identidade hoje,
     * entao esta e a unica oportunidade de garantir "um aluno, uma jornada".
     *
     * SEM TURMA NAO HA JORNADA. A turma e o contexto da plataforma: e dela que sai o
     * professor que avalia. Um aluno sem matricula ativa produziria submissoes que
     * nunca apareceriam na fila de ninguem — um beco sem saida silencioso. Melhor
     * dizer isso na cara, com 409, do que deixar o aluno escrever no vazio.
     *
     * A checagem vale para OBTER, e nao so para criar: quem e desmatriculado perde o
     * acesso a jornada. As linhas continuam todas no banco (a regra 2 e sobre o dado,
     * nao sobre a tela) e rematricular devolve tudo como estava.
     *
     * ALCANCE: este metodo e a porta de entrada de quase tudo do lado do aluno —
     * a trilha, o detalhe de fase, os tres POSTs de submissao e as conquistas passam
     * por aqui. Mudar a regra daqui muda a resposta de todos eles de uma vez.
     */
    @Transactional
    public JornadaDTO obterOuIniciarJornada(UUID alunoId) {
        if (!turmaFacade.alunoTemTurmaAtiva(alunoId)) {
            throw new AlunoSemTurmaException(
                    "Voce ainda nao esta matriculado em uma turma. Procure seu professor.");
        }

        Jornada jornada = jornadaRepository.findByAlunoId(alunoId)
                .orElseGet(() -> jornadaRepository.save(new Jornada(alunoId)));
        return JornadaDTO.de(jornada);
    }

    /**
     * A jornada pelo proprio id, sem a checagem de turma de obterOuIniciarJornada: e
     * uma consulta de quem e o dono, nao uma porta de entrada do aluno. Existe para a
     * gamificacao, que so conhece o jornadaId, descobrir a quem avisar da subida de
     * nivel (JC0086).
     */
    @Transactional(readOnly = true)
    public Optional<JornadaDTO> obterJornadaPorId(UUID jornadaId) {
        return jornadaRepository.findById(jornadaId).map(JornadaDTO::de);
    }
}
