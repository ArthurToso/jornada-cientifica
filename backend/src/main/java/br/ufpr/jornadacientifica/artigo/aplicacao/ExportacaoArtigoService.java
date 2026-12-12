package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.artigo.api.PacoteArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoArtigoDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.artigo.api.ReferenciaBibliograficaDTO;
import br.ufpr.jornadacientifica.artigo.api.TipoReferencia;
import br.ufpr.jornadacientifica.artigo.dominio.Afiliacao;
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
import java.util.List;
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
        List<ReferenciaBibliograficaDTO> citadas = CitacoesArtigo.selecionar(
                artigo, referenciaService.listar(alunoId), objectMapper);
        String latex = montarLatex(artigo, alunoId);
        try {
            return new PacoteArtigoDTO(criarZip(latex, artigo, alunoId, citadas), "artigo-jornada.zip");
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
                .append("\\title{").append(montarTitulo(artigo.secoes().get(0))).append("}\n")
                .append("\\author{").append(escaparTexto(usuario == null ? "" : usuario.nomeCompleto()))
                .append("\\\\").append(escaparTexto(Afiliacao.UNIVERSIDADE))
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
        latex.append("\\bibliographystyle{unsrt}\n\\bibliography{referencias}\n\\end{document}\n");
        return latex.toString();
    }

    /**
     * O titulo pode chegar nos dois formatos: TEXTO_CURTO nas versoes enviadas antes da
     * V41 e TEXTO_RICO desde entao. Quem decide e o formato gravado na submissao, nao o
     * da etapa — o aluno que nunca reenviou o titulo continua com a versao antiga.
     */
    private String montarTitulo(SecaoArtigoDTO titulo) {
        if ("TEXTO_CURTO".equals(titulo.formato())) {
            return escaparTexto(titulo.conteudo());
        }
        return DeltaParaLatex.converterEmLinha(titulo.conteudo(), objectMapper);
    }

    private byte[] criarZip(String latex, ArtigoMontadoDTO artigo, java.util.UUID alunoId,
                            List<ReferenciaBibliograficaDTO> citadas) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            adicionar(zip, "artigo.tex", latex);
            adicionar(zip, "referencias.bib", montarBibliografia(citadas));
            adicionar(zip, "README.txt", "Abra artigo.tex no Overleaf. O PDF final usa o mesmo conteudo convertido pelo sistema.\n");
            for (SecaoArtigoDTO secao : artigo.secoes()) {
                for (FiguraDTO figura : figuraService.listar(alunoId, secao.etapaId())) {
                    adicionarFigura(zip, figura);
                }
            }
        }
        return bytes.toByteArray();
    }

    private String montarBibliografia(List<ReferenciaBibliograficaDTO> citadas) {
        StringBuilder bib = new StringBuilder();
        for (ReferenciaBibliograficaDTO referencia : citadas) {
            TipoReferencia tipo = referencia.tipo() == null ? TipoReferencia.ARTIGO : referencia.tipo();
            String entrada = tipo == TipoReferencia.LIVRO ? "book" : tipo == TipoReferencia.SITE ? "misc" : "article";
            bib.append("@").append(entrada).append("{ref").append(referencia.id().toString().replace("-", "")).append(",\n")
                    .append("  author = {").append(escaparBib(referencia.autores())).append("},\n")
                    .append("  title = {").append(escaparBib(referencia.titulo())).append("},\n");
            if (referencia.ano() != null) {
                bib.append("  year = {").append(referencia.ano()).append("},\n");
            }
            if (referencia.veiculo() != null && !referencia.veiculo().isBlank()) {
                String campo = tipo == TipoReferencia.LIVRO ? "publisher" : tipo == TipoReferencia.SITE ? "howpublished" : "journal";
                bib.append("  ").append(campo).append(" = {").append(escaparBib(referencia.veiculo())).append("},\n");
            }
            if (referencia.doi() != null && !referencia.doi().isBlank()) {
                bib.append("  doi = {").append(escaparBib(referencia.doi())).append("},\n");
            }
            if (referencia.url() != null && !referencia.url().isBlank()) {
                bib.append("  note = {\\url{").append(escaparBib(referencia.url())).append("}},\n");
            }
            bib.append("}\n\n");
        }
        return bib.toString();
    }

    private String escaparBib(String valor) {
        return valor.replace("{", "\\{").replace("}", "\\}");
    }

    /**
     * O arquivo vai para o .zip COM extensao, mas o artigo.tex o chama SEM extensao
     * ({imagens/<id>}). Quem completa o nome e o pacote graphicx: ao receber um nome sem
     * extensao, ele procura o arquivo com cada extensao conhecida (.pdf, .png, .jpg...).
     * Sem a extensao no arquivo, o Overleaf nao reconhecia o tipo da imagem e a figura
     * sumia do PDF. O DeltaParaLatex nao sabe o tipo da figura, por isso o .tex fica sem.
     */
    private void adicionarFigura(ZipOutputStream zip, FiguraDTO figura) throws IOException {
        ArquivoDTO arquivo = arquivoFacade.obterMetadado(figura.arquivoId()).orElseThrow();
        zip.putNextEntry(new ZipEntry("imagens/" + figura.id() + extensaoDaFigura(arquivo.tipoConteudo())));
        try (InputStream conteudo = arquivoFacade.abrirConteudo(arquivo.id())) {
            conteudo.transferTo(zip);
        }
        zip.closeEntry();
    }

    /** Os tres tipos que o FiguraService aceita no cadastro. */
    static String extensaoDaFigura(String tipoConteudo) {
        if ("image/png".equals(tipoConteudo)) {
            return ".png";
        }
        if ("image/jpeg".equals(tipoConteudo)) {
            return ".jpg";
        }
        if ("application/pdf".equals(tipoConteudo)) {
            return ".pdf";
        }
        return "";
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
