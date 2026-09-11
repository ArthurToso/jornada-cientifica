package br.ufpr.jornadacientifica.turma;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A fronteira do modulo `turma`, escrita em vez de confiada a disciplina.
 *
 * Tres modulos passaram a chamar a TurmaFacade: submissao, arquivo e jornada. Se
 * `turma` chamar qualquer um deles de volta, o grafo de beans fecha um ciclo e o
 * Spring recusa subir a aplicacao — {@code allow-circular-references} e false desde
 * o Boot 2.6. E exatamente o caso descrito no ADR-003, 3.a, e o motivo pelo qual
 * este modulo depende so de `identidade`.
 *
 * O teste le os imports dos .java do modulo. E rustico de proposito: uma ferramenta
 * de analise de arquitetura resolveria o mesmo problema, mas seria uma dependencia
 * nova para uma regra de tres linhas.
 */
class TurmaSemDependenciasTest {

    private static final Path RAIZ_DO_MODULO =
            Paths.get("src/main/java/br/ufpr/jornadacientifica/turma");

    private static final String PREFIXO = "import br.ufpr.jornadacientifica.";

    /** Os unicos modulos que `turma` pode importar. `comum` e infraestrutura comum. */
    private static final List<String> MODULOS_PERMITIDOS = List.of("turma", "identidade", "comum");

    @Test
    void turmaSoImportaIdentidadeEComum() throws IOException {
        List<String> importsProibidos = new ArrayList<>();

        try (Stream<Path> arquivos = Files.walk(RAIZ_DO_MODULO)) {
            List<Path> fontes = arquivos
                    .filter(caminho -> caminho.toString().endsWith(".java"))
                    .toList();

            for (Path fonte : fontes) {
                for (String linha : Files.readAllLines(fonte)) {
                    String linhaLimpa = linha.trim();
                    if (!linhaLimpa.startsWith(PREFIXO)) {
                        continue;
                    }
                    String moduloImportado = extrairModulo(linhaLimpa);
                    if (!MODULOS_PERMITIDOS.contains(moduloImportado)) {
                        importsProibidos.add(fonte.getFileName() + ": " + linhaLimpa);
                    }
                }
            }
        }

        assertThat(importsProibidos)
                .as("turma nao pode importar outro modulo — ver ADR-006 e ADR-003, 3.a")
                .isEmpty();
    }

    private String extrairModulo(String linhaDeImport) {
        String depoisDoPrefixo = linhaDeImport.substring(PREFIXO.length());
        int fimDoModulo = depoisDoPrefixo.indexOf('.');
        if (fimDoModulo < 0) {
            return depoisDoPrefixo;
        }
        return depoisDoPrefixo.substring(0, fimDoModulo);
    }
}
