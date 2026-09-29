package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.PacoteArtigoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Compila o mesmo pacote entregue ao Overleaf com o Tectonic instalado no worker. ADR-001. */
@Service
public class PreviewArtigoService {
    private final ExportacaoArtigoService exportacao;
    private final String comandoTectonic;

    public PreviewArtigoService(
            ExportacaoArtigoService exportacao,
            @Value("${jornada.artigo.tectonic-comando:tectonic}") String comandoTectonic) {
        this.exportacao = exportacao;
        this.comandoTectonic = comandoTectonic;
    }

    public byte[] gerar(UUID alunoId) {
        return gerar(alunoId, 5);
    }

    public byte[] gerar(UUID alunoId, int faseLimite) {
        Path diretorio = null;
        try {
            diretorio = Files.createTempDirectory("jornada-artigo-");
            extrair(exportacao.exportarParaOverleaf(alunoId, faseLimite), diretorio);
            Process processo = new ProcessBuilder(comandoTectonic, "--outdir", diretorio.toString(), "artigo.tex")
                    .directory(diretorio.toFile()).redirectErrorStream(true).start();
            if (!processo.waitFor(60, TimeUnit.SECONDS)) {
                processo.destroyForcibly();
                throw new IllegalStateException("A compilacao do artigo excedeu o tempo limite.");
            }
            if (processo.exitValue() != 0) {
                throw new IllegalStateException("O Tectonic nao conseguiu compilar o artigo.");
            }
            return Files.readAllBytes(diretorio.resolve("artigo.pdf"));
        } catch (IOException e) {
            throw new IllegalStateException("O preview PDF requer o Tectonic instalado no worker.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("A compilacao do artigo foi interrompida.", e);
        } finally {
            apagarDiretorio(diretorio);
        }
    }

    private void extrair(PacoteArtigoDTO pacote, Path destino) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new java.io.ByteArrayInputStream(pacote.conteudo()))) {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                Path arquivo = destino.resolve(entrada.getName()).normalize();
                if (!arquivo.startsWith(destino)) {
                    throw new IllegalStateException("Pacote do artigo invalido.");
                }
                if (entrada.isDirectory()) {
                    Files.createDirectories(arquivo);
                } else {
                    Files.createDirectories(arquivo.getParent());
                    Files.copy(zip, arquivo);
                }
            }
        }
    }

    private void apagarDiretorio(Path diretorio) {
        if (diretorio == null) return;
        try (Stream<Path> caminhos = Files.walk(diretorio)) {
            caminhos.sorted(Comparator.reverseOrder()).forEach(caminho -> {
                try { Files.deleteIfExists(caminho); } catch (IOException ignorado) { }
            });
        } catch (IOException ignorado) { }
    }
}
