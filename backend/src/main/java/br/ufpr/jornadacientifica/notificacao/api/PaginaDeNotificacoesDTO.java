package br.ufpr.jornadacientifica.notificacao.api;

import java.util.List;

/**
 * Uma pagina da lista de notificacoes, mais recentes primeiro.
 *
 * Record proprio em vez de devolver o Page do Spring: o JSON do Page carrega dezenas de
 * campos internos (sort, pageable, numberOfElements...) e o proprio Spring avisa que
 * esse formato nao e estavel. Aqui o contrato e so o que a tela usa.
 */
public record PaginaDeNotificacoesDTO(List<NotificacaoDTO> itens, int pagina, int tamanho, long total) {
}
