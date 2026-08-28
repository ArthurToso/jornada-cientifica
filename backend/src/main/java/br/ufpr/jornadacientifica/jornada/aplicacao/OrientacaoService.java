package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.OrientacaoDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class OrientacaoService {

    private final OrientacaoRepository orientacaoRepository;
    private final FaseRepository faseRepository;

    public OrientacaoService(OrientacaoRepository orientacaoRepository, FaseRepository faseRepository) {
        this.orientacaoRepository = orientacaoRepository;
        this.faseRepository = faseRepository;
    }

    /**
     * Publica a orientacao de uma fase. Idempotente: se ja existir uma orientacao para
     * essa fase, so revisa o texto (atualizarTexto); se nao existir, cria. Nao segue
     * a regra de imutabilidade — nao ha versao anterior guardada.
     */
    @Transactional
    public OrientacaoDTO publicar(UUID faseId, String texto) {
        if (!faseRepository.existsById(faseId)) {
            throw new RecursoNaoEncontradoException("Fase nao encontrada.");
        }

        Optional<Orientacao> orientacaoExistente = orientacaoRepository.findByFaseId(faseId);
        Orientacao orientacao;
        if (orientacaoExistente.isPresent()) {
            orientacao = orientacaoExistente.get();
            orientacao.atualizarTexto(texto);
        } else {
            orientacao = new Orientacao(faseId, texto);
        }
        orientacaoRepository.save(orientacao);
        return OrientacaoDTO.de(orientacao);
    }

    @Transactional
    public OrientacaoDTO anexar(UUID faseId, UUID arquivoId) {
        Orientacao orientacao = orientacaoRepository.findByFaseId(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orientacao nao encontrada para esta fase."));
        orientacao.anexar(arquivoId);
        orientacaoRepository.save(orientacao);
        return OrientacaoDTO.de(orientacao);
    }
}
