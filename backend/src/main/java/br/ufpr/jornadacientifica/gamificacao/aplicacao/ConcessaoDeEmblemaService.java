package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import br.ufpr.jornadacientifica.gamificacao.dominio.EmblemaConquistado;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaConquistadoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Desbloqueia o emblema de uma fase concluida. RF34.
 */
@Service
public class ConcessaoDeEmblemaService {

    private final EmblemaRepository emblemaRepository;
    private final EmblemaConquistadoRepository emblemaConquistadoRepository;

    public ConcessaoDeEmblemaService(
            EmblemaRepository emblemaRepository, EmblemaConquistadoRepository emblemaConquistadoRepository) {
        this.emblemaRepository = emblemaRepository;
        this.emblemaConquistadoRepository = emblemaConquistadoRepository;
    }

    /**
     * Concede o emblema configurado para essa fase, se houver um e se o aluno ainda
     * nao o tiver.
     *
     * Como no XP, chamar de novo para a mesma fase e inofensivo: o aluno pode reabrir
     * uma etapa ja aprovada (regra 3), a fase deixa de estar completa e volta a ficar,
     * e o evento de conclusao sai outra vez.
     *
     * @return true se o emblema foi concedido agora.
     */
    @Transactional
    public boolean concederPelaFase(UUID jornadaId, int faseOrdem) {
        Optional<Emblema> emblema = emblemaRepository.findByCriterioFaseOrdem(faseOrdem);
        if (emblema.isEmpty()) {
            // Fase sem emblema cadastrado nao e erro: o catalogo e configuravel em
            // banco e o professor pode nao ter definido um emblema para ela.
            return false;
        }
        if (emblemaConquistadoRepository.existsByJornadaIdAndEmblemaId(jornadaId, emblema.get().getId())) {
            return false;
        }

        emblemaConquistadoRepository.save(new EmblemaConquistado(jornadaId, emblema.get().getId()));
        return true;
    }
}
