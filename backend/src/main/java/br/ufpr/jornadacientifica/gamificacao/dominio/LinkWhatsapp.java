package br.ufpr.jornadacientifica.gamificacao.dominio;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * O link "click to chat" do WhatsApp para o resgate de um beneficio (RF84), montado pelo
 * backend: https://wa.me/<numero>?text=<mensagem>.
 *
 * O sistema so PREPARA a mensagem: o WhatsApp abre com o texto na caixa, e quem clica em
 * Enviar e o aluno. Envio automatico exigiria a API paga do WhatsApp Business.
 *
 * Funcoes puras, sem Spring: a regra da mensagem e da codificacao fica testavel sozinha.
 */
public final class LinkWhatsapp {

    private LinkWhatsapp() {
        // so metodos estaticos
    }

    /**
     * A mensagem padrao da issue. Nao traz o nome da turma (a TurmaFacade so responde
     * vinculo, ADR-006 secao 2) nem "Prof."/"Profa." (o cadastro nao guarda tratamento):
     * usa o nome completo.
     */
    public static String mensagemDeResgate(
            String nomeDoProfessor, String nomeDoAluno, String tituloDoBeneficio, int ordemDaFase, String nomeDaFase) {
        return "Olá, " + nomeDoProfessor + "! Sou " + nomeDoAluno + " e conquistei o benefício \""
                + tituloDoBeneficio + "\" ao concluir a Fase " + ordemDaFase + " — " + nomeDaFase
                + ". Podemos agendar?";
    }

    /**
     * O link com a mensagem codificada.
     *
     * ARMADILHA: URLEncoder codifica para formulario HTML, e ai o espaco vira "+". Num link
     * wa.me o "+" chegaria como sinal de mais na mensagem; o espaco precisa ser "%20".
     * Acento, aspas e travessao saem em UTF-8 (%C3%A1, %22, %E2%80%94), que e o que o
     * WhatsApp espera.
     *
     * @param telefone so digitos, com o 55 (ver identidade TelefoneWhatsapp).
     */
    public static String montar(String telefone, String mensagem) {
        Objects.requireNonNull(telefone, "telefone e obrigatorio");
        Objects.requireNonNull(mensagem, "mensagem e obrigatoria");
        String codificada = URLEncoder.encode(mensagem, StandardCharsets.UTF_8).replace("+", "%20");
        return "https://wa.me/" + telefone + "?text=" + codificada;
    }
}
