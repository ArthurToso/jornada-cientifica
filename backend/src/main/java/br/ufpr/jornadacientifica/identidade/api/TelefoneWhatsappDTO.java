package br.ufpr.jornadacientifica.identidade.api;

/**
 * O telefone de WhatsApp do proprio professor, so digitos (ex.: 5541999998888), ou nulo
 * quando nao cadastrado (RF83). So a tela de Configuracoes do dono recebe este DTO.
 */
public record TelefoneWhatsappDTO(String telefone) {
}
