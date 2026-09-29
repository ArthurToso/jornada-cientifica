package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.artigo.dominio.Figura;
import br.ufpr.jornadacientifica.artigo.infra.FiguraRepository;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FiguraService {
    private static final long LIMITE_BYTES = 10 * 1024 * 1024;
    private final FiguraRepository repository;
    private final ArquivoFacade arquivoFacade;

    public FiguraService(FiguraRepository repository, ArquivoFacade arquivoFacade) {
        this.repository = repository;
        this.arquivoFacade = arquivoFacade;
    }

    @Transactional
    public FiguraDTO cadastrar(UUID alunoId, UUID etapaId, MultipartFile arquivo, String legenda, String fonte) {
        validar(arquivo, legenda);
        ArquivoDTO arquivoSalvo = arquivoFacade.armazenarImagemDaProducao(arquivo, alunoId);
        int ordem = repository.findByAlunoIdAndEtapaIdOrderByOrdemAsc(alunoId, etapaId).size() + 1;
        return toDto(repository.save(new Figura(alunoId, etapaId, arquivoSalvo.id(), legenda, fonte, ordem)));
    }

    @Transactional(readOnly = true)
    public List<FiguraDTO> listar(UUID alunoId, UUID etapaId) {
        List<FiguraDTO> resultado = new ArrayList<>();
        for (Figura figura : repository.findByAlunoIdAndEtapaIdOrderByOrdemAsc(alunoId, etapaId)) {
            resultado.add(toDto(figura));
        }
        return resultado;
    }

    private void validar(MultipartFile arquivo, String legenda) {
        if (arquivo == null || arquivo.isEmpty() || arquivo.getSize() > LIMITE_BYTES) {
            throw new RequisicaoInvalidaException("A figura deve ter entre 1 byte e 10 MB.");
        }
        String tipo = arquivo.getContentType();
        if (!"image/png".equals(tipo) && !"image/jpeg".equals(tipo) && !"application/pdf".equals(tipo)) {
            throw new RequisicaoInvalidaException("A figura deve ser PNG, JPEG ou PDF.");
        }
        if (legenda == null || legenda.isBlank() || legenda.length() > 500) {
            throw new RequisicaoInvalidaException("Informe uma legenda de até 500 caracteres.");
        }
    }

    private FiguraDTO toDto(Figura figura) {
        return new FiguraDTO(figura.getId(), figura.getEtapaId(), figura.getArquivoId(), figura.getLegenda(),
                figura.getFonte(), figura.getOrdem(), figura.getCriadaEm());
    }
}
