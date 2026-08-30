package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class EtapaService {

    private final EtapaRepository etapaRepository;
    private final FaseRepository faseRepository;

    public EtapaService(EtapaRepository etapaRepository, FaseRepository faseRepository) {
        this.etapaRepository = etapaRepository;
        this.faseRepository = faseRepository;
    }

    /** Usado pela JornadaFacade: outros modulos tratam "etapa inexistente" como
     * ausencia de valor, nao como erro (mesmo padrao de IdentidadeFacade.obterUsuario). */
    @Transactional(readOnly = true)
    public Optional<EtapaDTO> obterEtapa(UUID etapaId) {
        return etapaRepository.findById(etapaId).map(EtapaDTO::de);
    }

    /**
     * Etapas de uma fase, identificada pela ordem dela (1 a 5) e nao pelo UUID.
     *
     * A ordem e o unico identificador estavel de uma fase para quem esta fora do
     * modulo: o UUID e gerado na carga do catalogo e muda a cada banco novo. Devolve
     * lista vazia se a fase nao existir — ausencia, nao erro, como obterEtapa.
     */
    @Transactional(readOnly = true)
    public List<EtapaDTO> listarEtapasDaFase(int ordemDaFase) {
        Optional<Fase> fase = faseRepository.findByOrdem(ordemDaFase);
        if (fase.isEmpty()) {
            return List.of();
        }

        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.get().getId());
        List<EtapaDTO> dtos = new ArrayList<>();
        for (Etapa etapa : etapas) {
            dtos.add(EtapaDTO.de(etapa));
        }
        return dtos;
    }
}
