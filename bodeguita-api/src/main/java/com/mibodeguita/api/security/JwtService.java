package com.mibodeguita.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * Genera y valida los JSON Web Tokens (JWT).
 *
 * PATRÓN SINGLETON: Spring crea UNA sola instancia de este servicio
 * (alcance "singleton", que es el alcance por defecto y aquí se declara
 * explícitamente). Así la clave secreta se carga una única vez y todos los
 * componentes comparten el mismo objeto.
 */
@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${app.jwt.secret}") String secretoBase64,
                      @Value("${app.jwt.expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    /** Crea un token firmado (HMAC-SHA) con el usuario como "subject" y datos extra como claims. */
    public String generarToken(UserDetails usuario, Map<String, Object> claimsExtra) {
        Date ahora = new Date();
        return Jwts.builder()
                .claims(claimsExtra)
                .subject(usuario.getUsername())
                .issuer("mi-bodeguita-api")
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /** Lee el usuario del token. Lanza JwtException si la firma es inválida o el token expiró. */
    public String extraerUsername(String token) {
        return leerClaims(token).getSubject();
    }

    public boolean esValido(String token, UserDetails usuario) {
        Claims claims = leerClaims(token);
        return claims.getSubject().equals(usuario.getUsername())
                && claims.getExpiration().after(new Date());
    }

    public long getExpiracionMs() {
        return expiracionMs;
    }

    private Claims leerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
