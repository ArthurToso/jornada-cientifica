package br.ufpr.jornadacientifica.identidade.infra.seguranca;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * API stateless autenticada por JWT: sem sessao, sem CSRF (nao ha cookies), papel
 * verificado via authorities ROLE_ALUNO / ROLE_PROFESSOR extraidas do token.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Ativa o CorsConfigurationSource definido em comum/api/CorsConfig.
                // Precisa estar aqui: e o Spring Security que decide se o preflight
                // (OPTIONS, sem header Authorization) passa antes da autenticacao.
                .cors(Customizer.withDefaults())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacao -> autorizacao
                        // Os endpoints publicos: quem ainda nao tem conta precisa poder
                        // criar uma, e quem tem precisa poder entrar.
                        .requestMatchers("/api/auth/login", "/api/auth/cadastro").permitAll()
                        // A tela de cadastro apresenta as fases antes de a pessoa ter
                        // conta. Liberado so o GET: com o metodo no matcher, um POST ou
                        // PUT nesta rota nao casa com a regra, cai no anyRequest abaixo
                        // e continua exigindo token. As regras valem na ordem em que
                        // aparecem — a primeira que casar decide.
                        .requestMatchers(HttpMethod.GET, "/api/fases/apresentacao").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(excecao -> excecao
                        .authenticationEntryPoint(this::escreverNaoAutenticado)
                        .accessDeniedHandler(this::escreverAcessoNegado))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void escreverNaoAutenticado(
            jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            org.springframework.security.core.AuthenticationException ex) throws IOException {
        escreverProblema(response, HttpStatus.UNAUTHORIZED, "Autenticacao necessaria ou token invalido.");
    }

    private void escreverAcessoNegado(
            jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            org.springframework.security.access.AccessDeniedException ex) throws IOException {
        escreverProblema(response, HttpStatus.FORBIDDEN, "Voce nao tem permissao para acessar este recurso.");
    }

    private void escreverProblema(
            jakarta.servlet.http.HttpServletResponse response, HttpStatus status, String detalhe) throws IOException {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(problema));
    }
}
