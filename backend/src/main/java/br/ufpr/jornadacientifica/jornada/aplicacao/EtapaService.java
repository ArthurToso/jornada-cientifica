package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class EtapaService {

    private final EtapaRepository etapaRepository;

    public EtapaService(EtapaRepository etapaRepository) {
        this.etapaRepository = etapaRepository;
    }

    /** Usado pela JornadaFacade: outros modulos tratam "etapa inexistente" como
     * ausencia de valor, nao como erro (mesmo padrao de IdentidadeFacade.obterUsuario). */
    @Transactional(readOnly = true)
    public Optional<EtapaDTO> obterEtapa(UUID etapaId) {
        return etapaRepository.findById(etapaId).map(EtapaDTO::de);
    }
}
