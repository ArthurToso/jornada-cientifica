package br.ufpr.jornadacientifica.comum.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Libera o frontend Angular (outra origem: localhost:4200) a chamar esta API.
 *
 * Por que isso e necessario: o navegador bloqueia chamadas de uma origem para outra a
 * menos que o servidor responda dizendo que aceita. Origem = protocolo + host + porta,
 * entao localhost:4200 e localhost:8080 sao origens DIFERENTES, mesmo sendo a mesma
 * maquina. Sem esta configuracao o Angular recebe erro de CORS no navegador enquanto o
 * mesmo request via curl funciona normalmente — a restricao e do navegador, nao da API.
 *
 * Fica em comum, e nao dentro de identidade, porque vale para a aplicacao inteira; quem
 * ativa este bean e o SecurityConfig, com .cors(). O bean precisa existir ANTES do
 * filtro de autenticacao agir: a requisicao de preflight (OPTIONS) que o navegador
 * manda antes de um POST/PUT nao carrega o header Authorization, entao seria recusada
 * com 401 se tivesse que passar pela autenticacao.
 */
@Configuration
public class CorsConfig {

    private final List<String> origensPermitidas;

    public CorsConfig(@Value("${jornada.cors.origens}") List<String> origensPermitidas) {
        this.origensPermitidas = origensPermitidas;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(origensPermitidas);
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // O Angular precisa ler este header para nomear o arquivo no download do anexo:
        // por padrao o navegador so entrega ao JavaScript uma lista curta de headers.
        configuracao.setExposedHeaders(List.of("Content-Disposition"));
        // Sem cookies: a autenticacao e por token no header Authorization, entao nao ha
        // credencial de origem cruzada a permitir.
        configuracao.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/api/**", configuracao);
        return fonte;
    }
}
