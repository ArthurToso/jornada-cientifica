package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.PacoteArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.artigo.dominio.DeltaParaLatex;
import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.PerfilAcademicoDTO;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ExportacaoArtigoService {

    private final MontagemArtigoService montagemArtigoService;
    private final JornadaFacade jornadaFacade;
    private final ObjectMapper objectMapper;
    private final FiguraService figuraService;
    private final ArquivoFacade arquivoFacade;
    private final IdentidadeFacade identidadeFacade;
    private final ReferenciaBibliograficaService referenciaService;

    public ExportacaoArtigoService(
            MontagemArtigoService montagemArtigoService,
            JornadaFacade jornadaFacade,
            ObjectMapper objectMapper,
            FiguraService figuraService,
            ArquivoFacade arquivoFacade,
            IdentidadeFacade identidadeFacade,
            ReferenciaBibliograficaService referenciaService) {
        this.montagemArtigoService = montagemArtigoService;
        this.jornadaFacade = jornadaFacade;
        this.objectMapper = objectMapper;
        this.figuraService = figuraService;
        this.arquivoFacade = arquivoFacade;
        this.identidadeFacade = identidadeFacade;
        this.referenciaService = referenciaService;
    }

    @Transactional(readOnly = true)
    public PacoteArtigoDTO exportarParaOverleaf(java.util.UUID alunoId) {
        return exportarParaOverleaf(alunoId, 5);
    }

    @Transactional(readOnly = true)
    public PacoteArtigoDTO exportarParaOverleaf(java.util.UUID alunoId, int faseLimite) {
        java.util.UUID jornadaId = jornadaFacade.obterOuIniciarJornada(alunoId).id();
        ArtigoMontadoDTO artigo = faseLimite == 5
                ? montagemArtigoService.montar(jornadaId)
                : montagemArtigoService.montarAteFase(jornadaId, faseLimite);
        String latex = montarLatex(artigo, alunoId);
        try {
            return new PacoteArtigoDTO(criarZip(latex, artigo, alunoId), "artigo-jornada.zip");
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel criar o pacote do artigo.", e);
        }
    }

    private String montarLatex(ArtigoMontadoDTO artigo, java.util.UUID alunoId) {
        StringBuilder latex = new StringBuilder();
        UsuarioDTO usuario = identidadeFacade.obterUsuario(alunoId).orElse(null);
        PerfilAcademicoDTO perfil = identidadeFacade.obterPerfilAcademico(alunoId);
        latex.append("\\documentclass[12pt,a4paper]{article}\n")
                .append("\\usepackage[utf8]{inputenc}\n")
                .append("\\usepackage[T1]{fontenc}\n")
                .append("\\usepackage[brazil]{babel}\n")
                .append("\\usepackage{hyperref}\n")
                .append("\\usepackage{graphicx}\n")
                .append("\\title{").append(escaparTexto(artigo.secoes().get(0).conteudo())).append("}\n")
                .append("\\author{").append(escaparTexto(usuario == null ? "" : usuario.nomeCompleto()))
                .append("\\\\").append(escaparTexto(perfil.universidade() == null ? "" : perfil.universidade()))
                .append("\\\\").append(escaparTexto(perfil.curso() == null ? "" : perfil.curso()))
                .append("\\\\").append(escaparTexto(usuario == null ? "" : usuario.emailInstitucional()))
                .append("}\n\\date{}\n\\begin{document}\n\\maketitle\n");

        for (int indice = 1; indice < artigo.secoes().size(); indice++) {
            SecaoArtigoDTO secao = artigo.secoes().get(indice);
            latex.append("\\section{").append(escaparTexto(secao.titulo())).append("}\n");
            if ("TEXTO_CURTO".equals(secao.formato())) {
                latex.append(escaparTexto(secao.conteudo()));
            } else {
                latex.append(DeltaParaLatex.converter(secao.conteudo(), objectMapper));
            }
            for (FiguraDTO figura : figuraService.listar(alunoId, secao.etapaId())) {
                latex.append("\\begin{figure}[h]\n\\centering\n")
                        .append("\\includegraphics[width=\\linewidth]{imagens/").append(figura.id()).append("}\n")
                        .append("\\caption{").append(escaparTexto(figura.legenda())).append("}\n")
                        .append("\\end{figure}\n");
            }
            latex.append("\n\n");
        }
        latex.append("\\bibliographystyle{plain}\n\\bibliography{referencias}\n\\end{document}\n");
        return latex.toString();
    }

    private byte[] criarZip(String latex, ArtigoMontadoDTO artigo, java.util.UUID alunoId) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            adicionar(zip, "artigo.tex", latex);
            adicionar(zip, "referencias.bib", montarBibliografia(alunoId));
            adicionar(zip, "README.txt", "Abra artigo.tex no Overleaf. O PDF final usa o mesmo conteudo convertido pelo sistema.\n");
            for (SecaoArtigoDTO secao : artigo.secoes()) {
                for (FiguraDTO figura : figuraService.listar(alunoId, secao.etapaId())) {
                    adicionarFigura(zip, figura);
                }
            }
        }
        return bytes.toByteArray();
    }

    private String montarBibliografia(java.util.UUID alunoId) {
        StringBuilder bib = new StringBuilder();
        int indice = 1;
        for (br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO referencia : referenciaService.listar(alunoId)) {
            bib.append("@article{ref").append(indice).append(",\n")
                    .append("  author = {").append(escaparBib(referencia.autores())).append("},\n")
                    .append("  title = {").append(escaparBib(referencia.titulo())).append("},\n");
            if (referencia.ano() != null) {
                bib.append("  year = {").append(referencia.ano()).append("},\n");
            }
            if (referencia.veiculo() != null && !referencia.veiculo().isBlank()) {
                bib.append("  journal = {").append(escaparBib(referencia.veiculo())).append("},\n");
            }
            if (referencia.doi() != null && !referencia.doi().isBlank()) {
                bib.append("  doi = {").append(escaparBib(referencia.doi())).append("},\n");
            }
            bib.append("}\n\n");
            indice = indice + 1;
        }
        return bib.toString();
    }

    private String escaparBib(String valor) {
        return valor.replace("{", "\\{").replace("}", "\\}");
    }

    private void adicionarFigura(ZipOutputStream zip, FiguraDTO figura) throws IOException {
        ArquivoDTO arquivo = arquivoFacade.obterMetadado(figura.arquivoId()).orElseThrow();
        zip.putNextEntry(new ZipEntry("imagens/" + figura.id()));
        try (InputStream conteudo = arquivoFacade.abrirConteudo(arquivo.id())) {
            conteudo.transferTo(zip);
        }
        zip.closeEntry();
    }

    private void adicionar(ZipOutputStream zip, String nome, String conteudo) throws IOException {
        zip.putNextEntry(new ZipEntry(nome));
        zip.write(conteudo.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String escaparTexto(String texto) {
        return texto.replace("\\", "\\textbackslash{}").replace("&", "\\&").replace("%", "\\%");
    }
}
