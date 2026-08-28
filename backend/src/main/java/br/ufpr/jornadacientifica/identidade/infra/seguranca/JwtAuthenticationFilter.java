package br.ufpr.jornadacientifica.identidade.infra.seguranca;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Le o header {@code Authorization: Bearer <token>}, valida o JWT e, se valido,
 * autentica a requisicao no {@code SecurityContext} com a authority ROLE_&lt;papel&gt;.
 * Token ausente ou invalido apenas segue sem autenticar — quem decide se isso e um
 * problema e a regra de autorizacao do endpoint (permitAll ou authenticated/@PreAuthorize).
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXO_BEARER = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(PREFIXO_BEARER)) {
            String token = header.substring(PREFIXO_BEARER.length());
            try {
                UsuarioAutenticado usuarioAutenticado = jwtService.validar(token);
                String nomeAuthority = "ROLE_" + usuarioAutenticado.papel().name();
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(nomeAuthority));
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        usuarioAutenticado, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtInvalidoException ex) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
