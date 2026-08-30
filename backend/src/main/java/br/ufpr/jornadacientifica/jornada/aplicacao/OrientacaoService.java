package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.OrientacaoDTO;
import br.ufpr.jornadacientifica.jornada.dominio.AnexoDaOrientacao;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.infra.AnexoDaOrientacaoRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrientacaoService {

    private final OrientacaoRepository orientacaoRepository;
    private final AnexoDaOrientacaoRepository anexoRepository;
    private final FaseRepository faseRepository;
    private final ArquivoFacade arquivoFacade;

    public OrientacaoService(
            OrientacaoRepository orientacaoRepository,
            AnexoDaOrientacaoRepository anexoRepository,
            FaseRepository faseRepository,
            ArquivoFacade arquivoFacade) {
        this.orientacaoRepository = orientacaoRepository;
        this.anexoRepository = anexoRepository;
        this.faseRepository = faseRepository;
        this.arquivoFacade = arquivoFacade;
    }

    /**
     * Publica a orientacao de uma fase. Idempotente: se ja existir uma orientacao para
     * essa fase, so revisa o texto (atualizarTexto); se nao existir, cria. Nao segue
     * a regra de imutabilidade — nao ha versao anterior guardada.
     *
     * Nao mexe nos anexos: eles tem endpoints proprios. Antes da V8 este metodo tambem
     * trocava o anexo, e era por isso que republicar o texto substituia o arquivo.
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

    /**
     * Acrescenta um arquivo aos anexos da fase. NAO substitui os que ja existem.
     *
     * Reanexar o mesmo arquivo e ignorado em vez de gerar erro: a UNIQUE do banco
     * barraria com uma mensagem que nao diz nada ao professor, e o resultado que ele
     * espera ("esse arquivo esta anexado") ja e verdade.
     */
    @Transactional
    public void anexar(UUID faseId, UUID arquivoId) {
        Orientacao orientacao = exigirOrientacao(faseId);

        Optional<AnexoDaOrientacao> jaAnexado =
                anexoRepository.findByOrientacaoIdAndArquivoId(orientacao.getId(), arquivoId);
        if (jaAnexado.isPresent()) {
            return;
        }

        anexoRepository.save(new AnexoDaOrientacao(orientacao.getId(), arquivoId, proximaOrdem(orientacao.getId())));
        orientacao.registrarMudancaDeAnexos();
        orientacaoRepository.save(orientacao);
    }

    /**
     * Remove um anexo da orientacao e apaga o arquivo de vez — metadado e conteudo no
     * disco. Ver ArquivoService.remover para por que isso e seguro hoje.
     */
    @Transactional
    public void removerAnexo(UUID faseId, UUID arquivoId) {
        Orientacao orientacao = exigirOrientacao(faseId);

        AnexoDaOrientacao anexo = anexoRepository
                .findByOrientacaoIdAndArquivoId(orientacao.getId(), arquivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Este arquivo nao esta anexado a orientacao desta fase."));

        anexoRepository.delete(anexo);
        arquivoFacade.remover(arquivoId);

        orientacao.registrarMudancaDeAnexos();
        orientacaoRepository.save(orientacao);
    }

    /**
     * Metadados dos anexos da fase, na ordem em que o professor os anexou.
     *
     * Um anexo cujo arquivo nao existe mais e omitido em vez de virar um item quebrado
     * na tela. Isso nao deveria acontecer (remover apaga os dois lados juntos), mas o
     * disco pode ter sido mexido por fora.
     */
    @Transactional(readOnly = true)
    public List<ArquivoDTO> listarAnexos(UUID faseId) {
        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(faseId);
        if (orientacao.isEmpty()) {
            return List.of();
        }

        List<AnexoDaOrientacao> anexos =
                anexoRepository.findByOrientacaoIdOrderByOrdem(orientacao.get().getId());

        List<ArquivoDTO> metadados = new ArrayList<>();
        for (AnexoDaOrientacao anexo : anexos) {
            Optional<ArquivoDTO> metadado = arquivoFacade.obterMetadado(anexo.getArquivoId());
            if (metadado.isPresent()) {
                metadados.add(metadado.get());
            }
        }
        return metadados;
    }

    private Orientacao exigirOrientacao(UUID faseId) {
        return orientacaoRepository.findByFaseId(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Publique o texto da orientacao antes de mexer nos anexos."));
    }

    private int proximaOrdem(UUID orientacaoId) {
        Optional<AnexoDaOrientacao> ultimo =
                anexoRepository.findTopByOrientacaoIdOrderByOrdemDesc(orientacaoId);
        if (ultimo.isEmpty()) {
            return 1;
        }
        return ultimo.get().getOrdem() + 1;
    }
}
