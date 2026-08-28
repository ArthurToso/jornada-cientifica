package br.ufpr.jornadacientifica.identidade.infra.seguranca;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Gera e valida os JWT emitidos no login, usando a biblioteca jjwt (io.jsonwebtoken).
 * O usuario e identificado pelo claim padrao "jti" (id do token, aqui reaproveitado
 * como id do usuario) e pelo claim "sub" (subject, o e-mail institucional).
 */
@Service
public class JwtService {

    private static final String CLAIM_PAPEL = "papel";

    private final SecretKey chaveAssinatura;
    private final long expiracaoMinutos;

    public JwtService(
            @Value("${jornada.jwt.segredo}") String segredo,
            @Value("${jornada.jwt.expiracao-minutos}") long expiracaoMinutos) {
        // HS256 exige chave de no minimo 256 bits (32 bytes). Keys.hmacShaKeyFor lanca
        // WeakKeyException se o segredo configurado for curto demais.
        this.chaveAssinatura = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plusSeconds(expiracaoMinutos * 60);

        return Jwts.builder()
                .subject(usuario.getEmailInstitucional())
                .id(usuario.getId().toString())
                .claim(CLAIM_PAPEL, usuario.getPapel().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiraEm))
                .signWith(chaveAssinatura, Jwts.SIG.HS256)
                .compact();
    }

    public UsuarioAutenticado validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(chaveAssinatura)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return new UsuarioAutenticado(
                    UUID.fromString(claims.getId()),
                    claims.getSubject(),
                    Papel.valueOf(claims.get(CLAIM_PAPEL, String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            // JwtException cobre assinatura invalida, token expirado e token malformado.
            // IllegalArgumentException cobre token nulo ou vazio.
            throw new JwtInvalidoException("Token JWT invalido ou expirado.");
        }
    }
}
