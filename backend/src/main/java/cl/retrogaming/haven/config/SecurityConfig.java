package cl.retrogaming.haven.config;

import cl.retrogaming.haven.model.Usuario;
import cl.retrogaming.haven.repository.UsuarioRepository;
import cl.retrogaming.haven.service.TokenService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

/**
 * Seguridad de la API:
 * - Sin sesión en servidor (STATELESS): cada petición se autentica con "Authorization: Bearer <JWT>".
 * - Rutas públicas: login, registro, refresh, lectura del catálogo, Swagger y consola H2 (solo desarrollo).
 * - Escritura de catálogo y gestión de usuarios: rol ADMIN. Órdenes y perfil: cualquier usuario autenticado.
 * - CORS solo acepta el origen del frontend (FRONTEND_ORIGIN) y permite credenciales para la cookie de refresh.
 */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecretKey signingKey(@Value("${app.jwt-secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32)
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes; defínelo antes de iniciar.");
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) { return new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(key)); }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key) { return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build(); }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.frontend-origin}") String origin) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, @Qualifier("corsConfigurationSource") CorsConfigurationSource cors,
                                 UsuarioRepository usuarios) throws Exception {
        return http
            .cors(c -> c.configurationSource(cors))
            // Sin cookies de sesión para autenticar (el JWT va en un header) y la cookie de refresh es SameSite=Strict.
            .csrf(c -> c.disable())
            .headers(h -> h.frameOptions(f -> f.sameOrigin())) // la consola H2 usa frames
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(antMatcher("/swagger-ui/**"), antMatcher("/swagger-ui.html"), antMatcher("/v3/api-docs/**"),
                    antMatcher("/h2-console/**"), antMatcher("/error")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.POST, "/api/auth/login"), antMatcher(HttpMethod.POST, "/api/auth/register"),
                    antMatcher(HttpMethod.POST, "/api/auth/refresh")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/products/**"), antMatcher(HttpMethod.GET, "/api/categories/**")).permitAll()
                // Compra como invitado: crear un pedido y ver su boleta por id no exigen sesión; listar sí.
                .requestMatchers(antMatcher(HttpMethod.POST, "/api/orders"), antMatcher(HttpMethod.GET, "/api/orders/*")).permitAll()
                .requestMatchers(antMatcher("/api/products/**"), antMatcher("/api/categories/**"), antMatcher("/api/users/**")).hasRole("ADMIN")
                .requestMatchers(antMatcher("/api/orders/**"), antMatcher("/api/auth/**")).authenticated()
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(jwt -> {
                // Además de la firma y el vencimiento, se exige que sea token de acceso y que su versión siga vigente.
                Usuario usuario = usuarios.findById(jwt.getSubject()).orElseThrow(() -> new InvalidBearerTokenException("Usuario inexistente"));
                if (!"access".equals(jwt.getClaimAsString("type")) || TokenService.version(jwt) != usuario.getTokenVersion())
                    throw new InvalidBearerTokenException("Token de acceso inválido o revocado"); // -> 401, no 500
                // El rol se lee de la base de datos, no del token: si un admin cambia el rol, aplica de inmediato.
                return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority(usuario.getRol().autoridad())));
            })))
            .build();
    }
}
