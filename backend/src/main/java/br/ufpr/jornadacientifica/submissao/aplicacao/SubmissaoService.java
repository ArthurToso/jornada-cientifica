package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SubmissaoService {

    // Comparado como String literal, nao como o enum TipoProducao — submissao nao pode
    // importar jornada.dominio (regra de fronteira). O valor "TEXTO_CURTO" e conhecido
    // aqui so como dado do contrato publico (EtapaDTO.tipoProducao()), nao como tipo.
    private static final String TIPO_PRODUCAO_SUPORTADO = "TEXTO_CURTO";

    private final SubmissaoRepository submissaoRepository;
    private final JornadaFacade jornadaFacade;

    public SubmissaoService(SubmissaoRepository submissaoRepository, JornadaFacade jornadaFacade) {
        this.submissaoRepository = submissaoRepository;
        this.jornadaFacade = jornadaFacade;
    }

    /**
     * Registra uma nova tentativa de producao do aluno para uma etapa. Chama
     * JornadaFacade.registrarEnvio ao final, DENTRO desta mesma transacao (propagacao
     * REQUIRED, padrao do Spring) — a Submissao e o novo estado EM_ANALISE da etapa
     * commitam juntos, ou nenhum dos dois commita.
     *
     * Corrida de concorrencia (dois envios simultaneos calculando o mesmo
     * numeroVersao): a UNIQUE(jornada_id, etapa_id, numero_versao) da migration faz a
     * segunda transacao falhar na constraint em vez de corromper a ordenacao. Esse
     * erro nao e tratado/reenviado automaticamente ainda — fica para quando o
     * controller existir (ver plano da fatia).
     */
    @Transactional
    public SubmissaoDTO registrarSubmissao(UUID jornadaId, UUID etapaId, UUID alunoId, String conteudo) {
        EtapaDTO etapa = jornadaFacade.obterEtapa(etapaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa nao encontrada."));

        validarConteudo(etapa, conteudo);

        int proximaVersao = calcularProximaVersao(jornadaId, etapaId);
        Submissao submissao = new Submissao(jornadaId, etapaId, proximaVersao, conteudo, alunoId);
        submissaoRepository.save(submissao);

        jornadaFacade.registrarEnvio(jornadaId, etapaId);

        return SubmissaoDTO.de(submissao);
    }

    /** Regra 5: historico completo sempre consultavel. Mais recente primeiro. */
    @Transactional(readOnly = true)
    public List<SubmissaoDTO> listarHistorico(UUID jornadaId, UUID etapaId) {
        List<Submissao> submissoes =
                submissaoRepository.findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        List<SubmissaoDTO> dtos = new ArrayList<>();
        for (Submissao submissao : submissoes) {
            dtos.add(SubmissaoDTO.de(submissao));
        }
        return dtos;
    }

    /** Usado pela SubmissaoFacade. */
    @Transactional(readOnly = true)
    public Optional<SubmissaoDTO> buscarPorIdSeExistir(UUID submissaoId) {
        return submissaoRepository.findById(submissaoId).map(SubmissaoDTO::de);
    }

    /**
     * Regra 4 — "valor do momento" de uma etapa: o conteudo da submissao mais recente
     * APROVADA; se nenhuma foi aprovada ainda, o da mais recente enviada.
     *
     * Este e o UNICO lugar onde essa decisao de dois passos existe. Nenhum controller,
     * nenhuma outra service e nenhuma tela pode recalcular isso — quem precisar do
     * valor atual de uma etapa chama aqui.
     */
    @Transactional(readOnly = true)
    public Optional<SubmissaoDTO> valorDoMomento(UUID jornadaId, UUID etapaId) {
        List<Submissao> aprovadas = submissaoRepository.buscarComDecisaoMaisRecentesPrimeiro(
                jornadaId, etapaId, Decisao.APROVADO, Limit.of(1));
        if (!aprovadas.isEmpty()) {
            return Optional.of(SubmissaoDTO.de(aprovadas.get(0)));
        }
        return submissaoRepository
                .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId)
                .map(SubmissaoDTO::de);
    }

    private void validarConteudo(EtapaDTO etapa, String conteudo) {
        if (!TIPO_PRODUCAO_SUPORTADO.equals(etapa.tipoProducao())) {
            throw new ConteudoInvalidoException(
                    "Tipo de producao ainda nao suportado: " + etapa.tipoProducao());
        }

        int tamanho = conteudo.length();
        if (etapa.tamanhoMinimo() != null && tamanho < etapa.tamanhoMinimo()) {
            throw new ConteudoInvalidoException(
                    "Conteudo abaixo do tamanho minimo de " + etapa.tamanhoMinimo() + " caracteres.");
        }
        if (etapa.tamanhoMaximo() != null && tamanho > etapa.tamanhoMaximo()) {
            throw new ConteudoInvalidoException(
                    "Conteudo acima do tamanho maximo de " + etapa.tamanhoMaximo() + " caracteres.");
        }
    }

    private int calcularProximaVersao(UUID jornadaId, UUID etapaId) {
        Optional<Submissao> ultimaSubmissao =
                submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId);
        if (ultimaSubmissao.isPresent()) {
            return ultimaSubmissao.get().getNumeroVersao() + 1;
        }
        return 1;
    }
}
