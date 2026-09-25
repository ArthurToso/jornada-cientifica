package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.notificacao.api.ContagemDeNaoLidasDTO;
import br.ufpr.jornadacientifica.notificacao.api.NotificacaoDTO;
import br.ufpr.jornadacientifica.notificacao.api.PaginaDeNotificacoesDTO;
import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Casos de uso da central de notificacoes (RF79).
 *
 * Todo metodo de leitura ou de marcacao recebe o usuarioId de quem esta logado — o
 * controller tira do token — e so enxerga as notificacoes dele (regra 6).
 */
@Service
public class NotificacaoService {

    static final int TAMANHO_MAXIMO_DA_PAGINA = 50;

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    /**
     * Grava um aviso novo, a menos que ja exista um igual (mesmo destinatario, tipo e
     * origem). Devolve false quando nao gravou.
     *
     * A conferencia antes de gravar cobre o caso comum, um evento reprocessado. Dois
     * eventos iguais ao mesmo tempo ainda poderiam passar juntos pela conferencia; ai
     * quem segura e a restricao UNIQUE da V20, e o segundo INSERT falha.
     */
    @Transactional
    public boolean registrar(
            UUID destinatarioId, TipoNotificacao tipo, String titulo, String texto, String link, UUID origemId) {
        if (notificacaoRepository.existsByDestinatarioIdAndTipoAndOrigemId(destinatarioId, tipo, origemId)) {
            return false;
        }
        notificacaoRepository.save(new Notificacao(destinatarioId, tipo, titulo, texto, link, origemId));
        return true;
    }

    @Transactional(readOnly = true)
    public PaginaDeNotificacoesDTO listar(UUID usuarioId, int pagina, int tamanho) {
        exigirPaginacaoValida(pagina, tamanho);
        Page<Notificacao> encontradas = notificacaoRepository.findByDestinatarioIdOrderByCriadaEmDesc(
                usuarioId, PageRequest.of(pagina, tamanho));

        List<NotificacaoDTO> itens = new ArrayList<>();
        for (Notificacao notificacao : encontradas.getContent()) {
            itens.add(NotificacaoDTO.de(notificacao));
        }
        return new PaginaDeNotificacoesDTO(itens, pagina, tamanho, encontradas.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ContagemDeNaoLidasDTO contarNaoLidas(UUID usuarioId) {
        return new ContagemDeNaoLidasDTO(notificacaoRepository.countByDestinatarioIdAndLidaEmIsNull(usuarioId));
    }

    /**
     * Notificacao de outro usuario responde como inexistente (404), e nao como proibida
     * (403): um 403 confirmaria que aquele id existe.
     */
    @Transactional
    public void marcarComoLida(UUID usuarioId, UUID notificacaoId) {
        Notificacao notificacao = notificacaoRepository
                .findById(notificacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificacao nao encontrada."));
        if (!notificacao.pertenceA(usuarioId)) {
            throw new RecursoNaoEncontradoException("Notificacao nao encontrada.");
        }
        notificacao.marcarComoLida();
        notificacaoRepository.save(notificacao);
    }

    /**
     * Carrega as nao lidas e marca uma a uma pelo metodo de dominio, em vez de um UPDATE
     * em lote: sao poucas por usuario, e assim a regra de "nao trocar a data de quem ja
     * foi lida" continua morando so na entidade.
     */
    @Transactional
    public void marcarTodasComoLidas(UUID usuarioId) {
        List<Notificacao> naoLidas = notificacaoRepository.findByDestinatarioIdAndLidaEmIsNull(usuarioId);
        for (Notificacao notificacao : naoLidas) {
            notificacao.marcarComoLida();
        }
        notificacaoRepository.saveAll(naoLidas);
    }

    private void exigirPaginacaoValida(int pagina, int tamanho) {
        if (pagina < 0) {
            throw new PaginacaoInvalidaException("pagina nao pode ser negativa.");
        }
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO_DA_PAGINA) {
            throw new PaginacaoInvalidaException(
                    "tamanho deve ficar entre 1 e " + TAMANHO_MAXIMO_DA_PAGINA + ".");
        }
    }
}
