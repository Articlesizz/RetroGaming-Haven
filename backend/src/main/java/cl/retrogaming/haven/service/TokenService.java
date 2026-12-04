package cl.retrogaming.haven.service;

import cl.retrogaming.haven.model.Usuario;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

/**
 * Emite y lee los JWT (HS256 firmados con JWT_SECRET).
 * - access: 15 minutos, viaja en el header Authorization y el frontend lo guarda solo en memoria.
 * - refresh: 7 días, viaja únicamente en una cookie HttpOnly + SameSite=Strict limitada a /api/auth.
 * Ambos llevan "version": si el usuario cierra sesión o cambia contraseña, la versión sube y los tokens viejos dejan de servir.
 */
@Service
public class TokenService {
    public static final String COOKIE_REFRESH = "haven_refresh";
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final Duration duracionAcceso;
    private final Duration duracionRefresh;
    private final boolean cookieSegura;

    public TokenService(JwtEncoder encoder, JwtDecoder decoder,
                        @Value("${app.jwt.access-minutes:15}") long minutosAcceso,
                        @Value("${app.jwt.refresh-days:7}") long diasRefresh,
                        @Value("${app.cookie-secure:false}") boolean cookieSegura) {
        this.encoder = encoder;
        this.decoder = decoder;
        this.duracionAcceso = Duration.ofMinutes(minutosAcceso);
        this.duracionRefresh = Duration.ofDays(diasRefresh);
        this.cookieSegura = cookieSegura;
    }

    public String tokenAcceso(Usuario usuario) { return emitir(usuario, "access", duracionAcceso); }

    public String tokenRefresh(Usuario usuario) { return emitir(usuario, "refresh", duracionRefresh); }

    private String emitir(Usuario usuario, String tipo, Duration duracion) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("retro-gaming-haven")
            .subject(usuario.getId())
            .issuedAt(ahora)
            .expiresAt(ahora.plus(duracion))
            .claim("type", tipo)
            .claim("role", usuario.getRol().valor())
            .claim("version", usuario.getTokenVersion())
            .id(UUID.randomUUID().toString())
            .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    /** Verifica firma y vencimiento (lanza JwtException si el token es inválido). */
    public Jwt leer(String token) { return decoder.decode(token); }

    public static long version(Jwt jwt) {
        Object valor = jwt.getClaims().get("version");
        return valor instanceof Number n ? n.longValue() : -1;
    }

    public ResponseCookie cookieRefresh(String valor) {
        return cookie(valor, duracionRefresh);
    }

    public ResponseCookie cookieBorrada() { return cookie("", Duration.ZERO); }

    private ResponseCookie cookie(String valor, Duration edad) {
        return ResponseCookie.from(COOKIE_REFRESH, valor).httpOnly(true).secure(cookieSegura).sameSite("Strict")
            .path("/api/auth").maxAge(edad).build();
    }
}
