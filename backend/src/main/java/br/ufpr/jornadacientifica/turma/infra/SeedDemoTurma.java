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
 * Turma da demonstracao: profa@ufpr.br com aluno1, aluno2 e aluno3.
 *
 * A dona da turma e a PROFESSORA, e nao professor@ufpr.br: e ela quem assina a
 * orientacao e os pareceres em SeedDemoOrientacao e SeedDemoSubmissoes. Sem esta
 * turma, aqueles seeds quebrariam — nao ha jornada sem turma, e um professor so
 * avalia aluno dele.
 *
 * O @Order(15) encaixa no meio da cadeia existente: usuarios (1), catalogo (2),
 * usuarios da demo (10), ESTA TURMA (15), orientacao (20), submissoes (30). Precisa
 * vir depois de SeedDemoUsuarios, que cria a profa e o aluno3, e antes de
 * SeedDemoSubmissoes, que chama obterOuIniciarJornada.
 */
@Component
@Profile("local & demo")
@Order(15)
public class SeedDemoTurma implements ApplicationRunner {

    private static final String CODIGO = "TADS-MC-2026-1";
    private static final String NOME = "Metodologia Cientifica — TADS";
    private static final String PERIODO = "2026/1";

    /**
     * Os e-mails sao redeclarados aqui, e nao importados de SeedDemoUsuarios: aquela
     * classe mora em identidade.infra, e este modulo nao pode importar o infra de
     * outro modulo (secao 5 do CLAUDE.md). E a mesma escolha ja feita em
     * SeedDemoSubmissoes.
     */
    private static final String EMAIL_PROFESSORA = "profa@ufpr.br";
    private static final List<String> EMAILS_DOS_ALUNOS =
            List.of("aluno1@ufpr.br", "aluno2@ufpr.br", "aluno3@ufpr.br");

    private final TurmaService turmaService;
    private final MatriculaService matriculaService;
    private final TurmaRepository turmaRepository;
    private final IdentidadeFacade identidadeFacade;

    public SeedDemoTurma(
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

        Optional<UsuarioDTO> professora = identidadeFacade.obterUsuarioPorEmail(EMAIL_PROFESSORA);
        if (professora.isEmpty()) {
            return;
        }

        TurmaDTO turma = turmaService.criar(professora.get().id(), NOME, CODIGO, PERIODO);
        // A matricula e pelo id desde a JC0077; a seed so conhece o e-mail, entao
        // resolve pela IdentidadeFacade. Aluno que nao existe e pulado, como a professora.
        for (String email : EMAILS_DOS_ALUNOS) {
            Optional<UsuarioDTO> aluno = identidadeFacade.obterUsuarioPorEmail(email);
            if (aluno.isPresent()) {
                matriculaService.matricular(turma.id(), professora.get().id(), aluno.get().id());
            }
        }
    }
}
