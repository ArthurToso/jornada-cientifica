package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.BeneficioDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import br.ufpr.jornadacientifica.gamificacao.infra.BeneficioRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Cadastro dos beneficios do professor (RF76, ADR-009).
 *
 * O professorId vem sempre do token, e todo metodo que recebe um beneficioId confere
 * que ele e do professor que chamou (carregarDoProfessor). Sem isso, um professor
 * mexeria no beneficio de outro so trocando o UUID da URL (regra 6).
 */
@Service
public class BeneficioService {

    /** PDF ou imagem, como pede a issue. */
    private static final Set<String> TIPOS_DE_ANEXO_ACEITOS =
            Set.of("application/pdf", "image/png", "image/jpeg");

    private final BeneficioRepository beneficioRepository;
    private final JornadaFacade jornadaFacade;
    private final ArquivoFacade arquivoFacade;

    public BeneficioService(
            BeneficioRepository beneficioRepository, JornadaFacade jornadaFacade, ArquivoFacade arquivoFacade) {
        this.beneficioRepository = beneficioRepository;
        this.jornadaFacade = jornadaFacade;
        this.arquivoFacade = arquivoFacade;
    }

    @Transactional
    public BeneficioDTO criar(UUID professorId, UUID faseId, String titulo, String descricao) {
        exigirFase(faseId);
        Beneficio beneficio = new Beneficio(professorId, faseId, titulo, descricao);
        beneficioRepository.save(beneficio);
        return montar(beneficio);
    }

    /** Os beneficios do professor, do mais antigo para o mais novo. */
    @Transactional(readOnly = true)
    public List<BeneficioDTO> listarDoProfessor(UUID professorId) {
        List<BeneficioDTO> resultado = new ArrayList<>();
        for (Beneficio beneficio : beneficioRepository.findByProfessorIdOrderByCriadoEmAsc(professorId)) {
            resultado.add(montar(beneficio));
        }
        return resultado;
    }

    /**
     * Nesta versao, editar e sempre permitido: nada foi concedido ainda. A JC0081
     * acrescenta o 409 para beneficio ja concedido (ADR-009 secao 5).
     *
     * Nao ha save(): o beneficio foi carregado nesta transacao, e o JPA grava a mudanca
     * no commit (dirty checking).
     */
    @Transactional
    public BeneficioDTO editar(UUID beneficioId, UUID professorId, UUID faseId, String titulo, String descricao) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        exigirFase(faseId);
        beneficio.editar(faseId, titulo, descricao);
        return montar(beneficio);
    }

    @Transactional
    public BeneficioDTO desativar(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        beneficio.desativar();
        return montar(beneficio);
    }

    @Transactional
    public BeneficioDTO reativar(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        beneficio.reativar();
        return montar(beneficio);
    }

    /** Apaga o beneficio e o anexo dele. A JC0081 recusa isso para beneficio concedido. */
    @Transactional
    public void excluir(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        UUID anexoId = beneficio.getAnexoId();
        beneficioRepository.delete(beneficio);
        if (anexoId != null) {
            arquivoFacade.remover(anexoId);
        }
    }

    /**
     * Poe (ou troca) o anexo do beneficio. O anexo anterior, se havia, e apagado do
     * modulo arquivo: um beneficio tem um anexo so, e o antigo ficaria orfao.
     */
    @Transactional
    public BeneficioDTO anexar(UUID beneficioId, UUID professorId, MultipartFile anexo) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        exigirTipoAceito(anexo);

        ArquivoDTO guardado = arquivoFacade.armazenarAnexoDeBeneficio(anexo, professorId);
        UUID anterior = beneficio.trocarAnexo(guardado.id());
        if (anterior != null) {
            arquivoFacade.remover(anterior);
        }
        return montar(beneficio);
    }

    @Transactional
    public BeneficioDTO removerAnexo(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = carregarDoProfessor(beneficioId, professorId);
        UUID anterior = beneficio.removerAnexo();
        if (anterior != null) {
            arquivoFacade.remover(anterior);
        }
        return montar(beneficio);
    }

    /**
     * 404 se o beneficio nao existe; 403 se existe mas e de outro professor — o mesmo
     * criterio de TurmaService.carregarTurmaDoProfessor.
     */
    private Beneficio carregarDoProfessor(UUID beneficioId, UUID professorId) {
        Beneficio beneficio = beneficioRepository.findById(beneficioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Beneficio nao encontrado."));
        if (!beneficio.pertenceAo(professorId)) {
            throw new AccessDeniedException("Este beneficio e de outro professor.");
        }
        return beneficio;
    }

    /** A fase mora em jornada: quem confere que ela existe e a JornadaFacade. */
    private void exigirFase(UUID faseId) {
        if (!jornadaFacade.existeFase(faseId)) {
            throw new BeneficioInvalidoException("Fase nao encontrada.");
        }
    }

    private void exigirTipoAceito(MultipartFile anexo) {
        if (anexo.isEmpty()) {
            throw new BeneficioInvalidoException("O anexo esta vazio.");
        }
        String tipo = anexo.getContentType();
        if (tipo == null || !TIPOS_DE_ANEXO_ACEITOS.contains(tipo)) {
            throw new BeneficioInvalidoException("O anexo deve ser PDF, PNG ou JPEG.");
        }
    }

    private BeneficioDTO montar(Beneficio beneficio) {
        ArquivoDTO anexo = null;
        if (beneficio.getAnexoId() != null) {
            Optional<ArquivoDTO> metadado = arquivoFacade.obterMetadado(beneficio.getAnexoId());
            if (metadado.isPresent()) {
                anexo = metadado.get();
            }
        }
        return new BeneficioDTO(
                beneficio.getId(),
                beneficio.getFaseId(),
                beneficio.getTitulo(),
                beneficio.getDescricao(),
                anexo,
                beneficio.isAtivo(),
                beneficio.getCriadoEm());
    }
}
