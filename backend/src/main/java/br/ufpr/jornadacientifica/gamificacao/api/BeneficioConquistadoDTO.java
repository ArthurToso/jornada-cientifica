package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.UUID;

/**
 * Um beneficio que o aluno ganhou, na tela de Conquistas (RF77).
 *
 * utilizadoEm e nulo enquanto o beneficio esta disponivel; a JC0082 passa a preenche-lo
 * quando o professor marcar o uso. anexo e nulo quando o beneficio nao tem.
 *
 * linkWhatsapp (JC0088) e o link wa.me com a mensagem de resgate, montado no backend.
 * Vem nulo se o professor nao ligou o resgate pelo WhatsApp ou nao tem telefone. O
 * numero nunca vem em campo separado: so dentro do link, e so para quem ganhou.
 * resgatePorWhatsapp diz se a opcao esta ligada, para a tela saber quando mostrar
 * "combine com seu professor" (ligada, mas sem telefone).
 */
public record BeneficioConquistadoDTO(
        UUID beneficioId,
        UUID faseId,
        String titulo,
        String descricao,
        ArquivoDTO anexo,
        Instant concedidoEm,
        Instant utilizadoEm,
        boolean resgatePorWhatsapp,
        String linkWhatsapp) {
}
