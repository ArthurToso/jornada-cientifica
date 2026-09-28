package br.ufpr.jornadacientifica.biblioteca.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.biblioteca.api.MaterialDTO;
import br.ufpr.jornadacientifica.biblioteca.api.OpcoesBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import br.ufpr.jornadacientifica.biblioteca.infra.MaterialRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final ArquivoFacade arquivoFacade;
    private final JornadaFacade jornadaFacade;

    public MaterialService(
            MaterialRepository materialRepository, ArquivoFacade arquivoFacade, JornadaFacade jornadaFacade) {
        this.materialRepository = materialRepository;
        this.arquivoFacade = arquivoFacade;
        this.jornadaFacade = jornadaFacade;
    }

    /**
     * Publica material de apoio e RF37, RF38.
     *
     * O arquivo fica fora do banco; por isso as duas gravacoes sao compensadas em
     * caso de falha. Uma transacao externa faria o delete fisico sobreviver ao rollback
     * do banco.
     *
     * ponytail: sem reconciliacao automatica de arquivos abandonados; adicionar um job
     * de reconciliacao quando o filesystem deixar de ser apenas armazenamento local.
     */
    public MaterialDTO publicar(
            UUID professorId,
            MultipartFile arquivo,
            String titulo,
            String descricao,
            UUID faseId,
            String categoria) {
        try {
            Material.validarMetadados(titulo, descricao, categoria);
        } catch (IllegalArgumentException erro) {
            throw new MaterialInvalidoException(erro.getMessage());
        }
        if (faseId != null && !jornadaFacade.existeFase(faseId)) {
            throw new MaterialInvalidoException("A fase informada nao existe.");
        }

        ArquivoDTO arquivoGuardado = arquivoFacade.armazenarMaterialDaBiblioteca(arquivo, professorId);
        try {
            Material material = new Material(
                    arquivoGuardado.id(), professorId, faseId, titulo, descricao, categoria);
            materialRepository.save(material);
            return MaterialDTO.de(material, arquivoGuardado);
        } catch (RuntimeException erro) {
            arquivoFacade.remover(arquivoGuardado.id());
            throw erro;
        }
    }

    @Transactional(readOnly = true)
    public OpcoesBibliotecaDTO listarOpcoes() {
        return new OpcoesBibliotecaDTO(
                jornadaFacade.listarResumosDasFases(),
                materialRepository.findDistinctCategoriaByCategoriaIsNotNullOrderByCategoriaAsc());
    }
}
