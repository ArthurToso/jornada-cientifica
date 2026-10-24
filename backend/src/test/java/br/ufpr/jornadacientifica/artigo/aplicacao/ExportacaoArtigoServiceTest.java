package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.PacoteArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoDTO;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

class ExportacaoArtigoServiceTest {

    @Test
    void criaZipComTexReferenciasEInstrucoes() throws Exception {
        UUID alunoId = UUID.randomUUID();
        UUID jornadaId = UUID.randomUUID();
        JornadaFacade jornada = mock(JornadaFacade.class);
        MontagemArtigoService montagem = mock(MontagemArtigoService.class);
        when(jornada.obterOuIniciarJornada(alunoId))
                .thenReturn(new JornadaDTO(jornadaId, alunoId, Instant.now()));
        FiguraService figuras = mock(FiguraService.class);
        ArquivoFacade arquivos = mock(ArquivoFacade.class);
        IdentidadeFacade identidade = mock(IdentidadeFacade.class);
        ReferenciaBibliograficaService referencias = mock(ReferenciaBibliograficaService.class);
        when(identidade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Ana", "ana@ufpr.br", "ALUNO")));
        when(identidade.obterPerfilAcademico(alunoId)).thenReturn(new PerfilAcademicoDTO("TADS"));
        when(referencias.listar(alunoId)).thenReturn(List.of());
        when(figuras.listar(eq(alunoId), org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(montagem.montar(jornadaId)).thenReturn(new ArtigoMontadoDTO(jornadaId, List.of(
                new SecaoArtigoDTO("titulo", "Título", UUID.randomUUID(), "TEXTO_CURTO", "Meu artigo"),
                new SecaoArtigoDTO("resumo", "Resumo", UUID.randomUUID(), "TEXTO_RICO", "{\"ops\":[{\"insert\":\"Resumo\\n\"}]}"))));

        PacoteArtigoDTO pacote = new ExportacaoArtigoService(montagem, jornada, new ObjectMapper(), figuras, arquivos, identidade, referencias)
                .exportarParaOverleaf(alunoId);

        assertThat(pacote.nomeArquivo()).isEqualTo("artigo-jornada.zip");
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(pacote.conteudo()))) {
            assertThat(zip.getNextEntry().getName()).isEqualTo("artigo.tex");
            assertThat(zip.getNextEntry().getName()).isEqualTo("referencias.bib");
            assertThat(zip.getNextEntry().getName()).isEqualTo("README.txt");
        }
    }

    @Test
    void tituloEmTextoRicoViraLatexFormatadoNoTitle() throws Exception {
        String delta = "{\"ops\":[{\"insert\":\"Estudo de \"},"
                + "{\"insert\":\"Zea mays\",\"attributes\":{\"italic\":true}},{\"insert\":\"\\n\"}]}";

        String latex = exportarComTitulo("TEXTO_RICO", delta);

        assertThat(latex).contains("\\title{Estudo de \\textit{Zea mays}}");
        assertThat(latex).doesNotContain("ops");
    }

    @Test
    void tituloAntigoEmTextoCurtoContinuaEscapado() throws Exception {
        // Submissoes de antes da V41 continuam TEXTO_CURTO: o formato e o da submissao.
        String latex = exportarComTitulo("TEXTO_CURTO", "P&D em 100% dos casos");

        assertThat(latex).contains("\\title{P\\&D em 100\\% dos casos}");
    }

    /** So alunos da UFPR usam a plataforma (24/10/2026): a afiliacao e fixa. */
    @Test
    void afiliacaoUsaAUniversidadeFederalDoParana() throws Exception {
        String latex = exportarComTitulo("TEXTO_CURTO", "Um titulo");

        assertThat(latex).contains("Ana\\\\Universidade Federal do Paraná\\\\TADS");
    }

    private String exportarComTitulo(String formato, String conteudo) throws Exception {
        UUID alunoId = UUID.randomUUID();
        UUID jornadaId = UUID.randomUUID();
        JornadaFacade jornada = mock(JornadaFacade.class);
        MontagemArtigoService montagem = mock(MontagemArtigoService.class);
        when(jornada.obterOuIniciarJornada(alunoId))
                .thenReturn(new JornadaDTO(jornadaId, alunoId, Instant.now()));
        FiguraService figuras = mock(FiguraService.class);
        IdentidadeFacade identidade = mock(IdentidadeFacade.class);
        ReferenciaBibliograficaService referencias = mock(ReferenciaBibliograficaService.class);
        when(identidade.obterUsuario(alunoId)).thenReturn(Optional.of(
                new UsuarioDTO(alunoId, "Ana", "ana@ufpr.br", "ALUNO")));
        when(identidade.obterPerfilAcademico(alunoId)).thenReturn(new PerfilAcademicoDTO("TADS"));
        when(referencias.listar(alunoId)).thenReturn(List.of());
        when(figuras.listar(eq(alunoId), org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(montagem.montar(jornadaId)).thenReturn(new ArtigoMontadoDTO(jornadaId, List.of(
                new SecaoArtigoDTO("titulo", "Título", UUID.randomUUID(), formato, conteudo))));

        PacoteArtigoDTO pacote = new ExportacaoArtigoService(montagem, jornada, new ObjectMapper(), figuras,
                mock(ArquivoFacade.class), identidade, referencias)
                .exportarParaOverleaf(alunoId);

        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(pacote.conteudo()))) {
            zip.getNextEntry();
            return new String(zip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}
