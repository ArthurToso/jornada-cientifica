package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do cadastro do telefone de WhatsApp (RF83). Vem como o professor digitou, com ou
 * sem mascara: quem valida e normaliza e TelefoneWhatsapp, no dominio. Aqui so se barra
 * o vazio e o absurdamente longo.
 */
public record TelefoneWhatsappRequest(
        @NotBlank(message = "telefone e obrigatorio")
        @Size(max = 30, message = "telefone deve ter no maximo 30 caracteres")
        String telefone) {
}
