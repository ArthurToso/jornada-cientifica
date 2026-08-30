package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseParaProfessorDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Catalogo de fases na visao do professor, com a orientacao ja publicada em cada uma.
 *
 * Separado de {@link TrilhaService} de proposito: a trilha e sempre relativa a um
 * aluno (estado da etapa, XP, desbloqueio), e aqui nao existe aluno no contexto.
 * Misturar os dois obrigaria a inventar um aluno para o professor consultar o proprio
 * material.
 */
@Service
public class CatalogoDeFasesService {

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;
    private final OrientacaoRepository orientacaoRepository;
    private final ArquivoFacade arquivoFacade;

    public CatalogoDeFasesService(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            OrientacaoRepository orientacaoRepository,
            ArquivoFacade arquivoFacade) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.orientacaoRepository = orientacaoRepository;
        this.arquivoFacade = arquivoFacade;
    }

    /** As 5 fases na ordem, cada uma com a orientacao publicada (se houver). */
    @Transactional(readOnly = true)
    public List<FaseParaProfessorDTO> listar() {
        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseParaProfessorDTO> resultado = new ArrayList<>();
        for (Fase fase : fases) {
            resultado.add(montar(fase));
        }
        return resultado;
    }

    private FaseParaProfessorDTO montar(Fase fase) {
        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(fase.getId());
        int totalEtapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId()).size();

        return new FaseParaProfessorDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                totalEtapas,
                orientacao.map(Orientacao::getTexto).orElse(null),
                buscarAnexo(orientacao),
                orientacao.map(Orientacao::getAtualizadaEm).orElse(null));
    }

    /**
     * O anexo mora no modulo {@code arquivo}; aqui so guardamos o UUID dele. Por isso a
     * resolucao passa pela Facade, e nao por um join — nao ha foreign key entre tabelas
     * de modulos diferentes.
     */
    private ArquivoDTO buscarAnexo(Optional<Orientacao> orientacao) {
        if (orientacao.isEmpty() || orientacao.get().getAnexoArquivoId() == null) {
            return null;
        }
        return arquivoFacade.obterMetadado(orientacao.get().getAnexoArquivoId()).orElse(null);
    }
}
