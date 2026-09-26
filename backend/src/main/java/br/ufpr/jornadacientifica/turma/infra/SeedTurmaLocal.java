package br.ufpr.jornadacientifica.turma.infra;

import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.turma.aplicacao.MatriculaService;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
import br.ufpr.jornadacientifica.turma.api.TurmaDTO;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Turma do perfil `local` puro: professor@ufpr.br com aluno1 e aluno2.
 *
 * {@code @Profile("local & !demo")} — expressao de perfil, irma da
 * {@code "local & demo"} que os outros seeds ja usam. O {@code !demo} e necessario
 * porque um aluno so pode ter UMA matricula ativa (indice unico parcial da V14): se
 * as duas turmas fossem criadas juntas, a segunda a rodar bateria na restricao.
 * No perfil de demonstracao quem manda e SeedDemoTurma.
 *
 * Roda depois dos usuarios (@Order 1) e antes de qualquer coisa que crie jornada,
 * porque desde esta fatia nao ha jornada sem turma.
 */
@Component
@Profile("local & !demo")
@Order(5)
public class SeedTurmaLocal implements ApplicationRunner {

    private static final String CODIGO = "TADS-MC-2026-1";
    private static final String NOME = "Metodologia Cientifica — TADS";
    private static final String PERIODO = "2026/1";

    private static final String EMAIL_PROFESSOR = "professor@ufpr.br";
    private static final List<String> EMAILS_DOS_ALUNOS = List.of("aluno1@ufpr.br", "aluno2@ufpr.br");

    private final TurmaService turmaService;
    private final MatriculaService matriculaService;
    private final TurmaRepository turmaRepository;
    private final IdentidadeFacade identidadeFacade;

    public SeedTurmaLocal(
            TurmaService turmaService,
            MatriculaService matriculaService,
            TurmaRepository turmaRepository,
            IdentidadeFacade identidadeFacade) {
        this.turmaService = turmaService;
        this.matriculaService = matriculaService;
        this.turmaRepository = turmaRepository;
        this.identidadeFacade = identidadeFacade;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (turmaRepository.existsByCodigo(CODIGO)) {
            return;
        }

        Optional<UsuarioDTO> professor = identidadeFacade.obterUsuarioPorEmail(EMAIL_PROFESSOR);
        if (professor.isEmpty()) {
            return;
        }

        TurmaDTO turma = turmaService.criar(professor.get().id(), NOME, CODIGO, PERIODO);
        // A matricula e pelo id desde a JC0077; a seed so conhece o e-mail, entao
        // resolve pela IdentidadeFacade. Aluno que nao existe e pulado, como o professor.
        for (String email : EMAILS_DOS_ALUNOS) {
            Optional<UsuarioDTO> aluno = identidadeFacade.obterUsuarioPorEmail(email);
            if (aluno.isPresent()) {
                matriculaService.matricular(turma.id(), professor.get().id(), aluno.get().id());
            }
        }
    }
}
