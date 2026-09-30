package br.ufpr.jornadacientifica.biblioteca.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.biblioteca.api.MaterialDTO;
import br.ufpr.jornadacientifica.biblioteca.api.OpcoesBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.api.EstatisticasBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.api.MaterialEstatisticaDTO;
import br.ufpr.jornadacientifica.biblioteca.api.DistribuicaoAcessosPorFaseDTO;
import br.ufpr.jornadacientifica.biblioteca.api.AtualizacaoMaterialRequest;
import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import br.ufpr.jornadacientifica.biblioteca.infra.MaterialRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;

@Service
public class MaterialService {

    private static final Set<String> FORMATOS_DE_VIDEO = Set.of("video/mp4", "video/webm", "video/ogg");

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
                materialRepository.listarCategorias());
    }

    @Transactional(readOnly = true)
    public List<MaterialDTO> buscar(String termo, UUID faseId, String categoria) {
        String termoNormalizado = normalizar(termo);
        String categoriaNormalizada = normalizar(categoria);
        return materialRepository.buscarVisiveis(termoNormalizado, faseId, categoriaNormalizada)
                .stream()
                .map(this::materialDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MaterialDTO> listarDoProfessor(UUID professorId) {
        return materialRepository.findAllByProfessorIdOrderByPublicadoEmDesc(professorId)
                .stream().map(this::materialDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialDTO> recomendarPara(UUID alunoId) {
        UUID faseAtualId = jornadaFacade.obterFaseAtualDoAluno(alunoId).orElse(null);
        return materialRepository.buscarRecomendados(faseAtualId)
                .stream()
                .map(this::materialDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public MaterialDTO obterParaDownload(UUID materialId, UUID usuarioId, boolean professor) {
        Material material = obterAcessivel(materialId, usuarioId, professor);
        if (!professor) {
            material.registrarDownload();
        }
        return materialDTO(material);
    }

    @Transactional
    public MaterialDTO obterParaReproducao(UUID materialId, UUID usuarioId, boolean professor) {
        Material material = obterAcessivel(materialId, usuarioId, professor);
        MaterialDTO materialDTO = materialDTO(material);
        if (!FORMATOS_DE_VIDEO.contains(materialDTO.arquivo().tipoConteudo().toLowerCase())) {
            throw new MaterialInvalidoException("Este material nao possui formato de video suportado.");
        }
        if (!professor) {
            material.registrarVisualizacao();
        }
        return materialDTO;
    }

    @Transactional(readOnly = true)
    public EstatisticasBibliotecaDTO estatisticas(UUID professorId) {
        List<Material> materiais = materialRepository.findAllByProfessorIdOrderByPublicadoEmDesc(professorId);
        List<MaterialEstatisticaDTO> itens = materiais.stream()
                .map(material -> new MaterialEstatisticaDTO(
                        material.getId(), material.getTitulo(), material.getFaseId(),
                        material.getVisualizacoes(), material.getDownloads()))
                .toList();
        Map<UUID, Long> acessosPorFase = new HashMap<>();
        for (Material material : materiais) {
            acessosPorFase.merge(material.getFaseId(),
                    material.getVisualizacoes() + material.getDownloads(), Long::sum);
        }
        List<DistribuicaoAcessosPorFaseDTO> distribuicao = acessosPorFase.entrySet().stream()
                .map(entrada -> new DistribuicaoAcessosPorFaseDTO(entrada.getKey(), entrada.getValue()))
                .sorted(Comparator.comparingLong(DistribuicaoAcessosPorFaseDTO::acessos).reversed())
                .toList();
        MaterialEstatisticaDTO maisAcessado = itens.stream()
                .max(Comparator.comparingLong(item -> item.visualizacoes() + item.downloads()))
                .orElse(null);
        return new EstatisticasBibliotecaDTO(
                materiais.size(),
                materiais.stream().mapToLong(Material::getVisualizacoes).sum(),
                materiais.stream().mapToLong(Material::getDownloads).sum(),
                maisAcessado, distribuicao, itens);
    }

    @Transactional
    public MaterialDTO atualizarMetadados(
            UUID professorId, UUID materialId, AtualizacaoMaterialRequest requisicao) {
        Material material = obterDoProfessor(materialId, professorId);
        validarFase(requisicao.faseId());
        try {
            material.atualizarMetadados(
                    requisicao.faseId(), requisicao.titulo(), requisicao.descricao(), requisicao.categoria());
        } catch (IllegalArgumentException erro) {
            throw new MaterialInvalidoException(erro.getMessage());
        }
        return materialDTO(material);
    }

    @Transactional
    public MaterialDTO alterarVisibilidade(UUID professorId, UUID materialId, boolean visivel) {
        Material material = obterDoProfessor(materialId, professorId);
        material.alterarVisibilidade(visivel);
        return materialDTO(material);
    }

    @Transactional
    public void substituirArquivo(
            UUID professorId, UUID materialId, MultipartFile arquivo) {
        Material material = obterDoProfessor(materialId, professorId);
        ArquivoDTO arquivoAnterior = arquivoFacade.obterMetadado(material.getArquivoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo do material nao encontrado."));
        ArquivoDTO arquivoNovo = arquivoFacade.armazenarMaterialDaBiblioteca(arquivo, professorId);
        material.substituirArquivo(arquivoNovo.id());
        arquivoFacade.remover(arquivoAnterior.id());
    }

    @Transactional
    public void remover(UUID professorId, UUID materialId) {
        Material material = obterDoProfessor(materialId, professorId);
        materialRepository.delete(material);
        arquivoFacade.remover(material.getArquivoId());
    }

    private Material obterDoProfessor(UUID materialId, UUID professorId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material nao encontrado."));
        if (!material.pertenceAo(professorId)) {
            throw new RecursoNaoEncontradoException("Material nao encontrado.");
        }
        return material;
    }

    private void validarFase(UUID faseId) {
        if (faseId != null && !jornadaFacade.existeFase(faseId)) {
            throw new MaterialInvalidoException("A fase informada nao existe.");
        }
    }

    private MaterialDTO materialDTO(Material material) {
        ArquivoDTO arquivo = arquivoFacade.obterMetadado(material.getArquivoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo do material nao encontrado."));
        return MaterialDTO.de(material, arquivo);
    }

    private Material obterAcessivel(UUID materialId, UUID usuarioId, boolean professor) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material nao encontrado."));
        if (!material.isVisivel() && !(professor && material.pertenceAo(usuarioId))) {
            throw new RecursoNaoEncontradoException("Material nao encontrado.");
        }
        return material;
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
