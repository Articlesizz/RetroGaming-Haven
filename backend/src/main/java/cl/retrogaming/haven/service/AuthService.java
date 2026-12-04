package cl.retrogaming.haven.service;

import cl.retrogaming.haven.dto.LoginRequest;
import cl.retrogaming.haven.dto.UsuarioDto;
import cl.retrogaming.haven.model.Usuario;
import cl.retrogaming.haven.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/** Login, registro, renovación con rotación del refresh token y cierre de sesión. */
@Service
@Transactional
public class AuthService {
    /** Resultado interno: el controlador pone el refresh en la cookie y el resto en el cuerpo. */
    public record SesionEmitida(String accessToken, String refreshToken, UsuarioDto usuario) { }

    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwords;
    private final TokenService tokens;

    public AuthService(UsuarioRepository usuarios, UsuarioService usuarioService, PasswordEncoder passwords, TokenService tokens) {
        this.usuarios = usuarios;
        this.usuarioService = usuarioService;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    public SesionEmitida login(LoginRequest datos) {
        // Mismo mensaje si el usuario no existe o la clave es incorrecta: no se revela qué cuentas existen.
        Usuario usuario = usuarios.findByUsername(datos.username() == null ? "" : datos.username().trim())
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Credenciales incorrectas"));
        if (datos.password() == null || !passwords.matches(datos.password(), usuario.getPasswordHash()))
            throw new ResponseStatusException(UNAUTHORIZED, "Credenciales incorrectas");
        return emitir(usuario);
    }

    public SesionEmitida registrar(UsuarioDto datos) { return emitir(usuarioService.registrar(datos)); }

    /** Valida el refresh de la cookie y lo rota: el refresh usado queda invalidado (si alguien lo robó, ya no sirve). */
    public SesionEmitida renovar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) throw new ResponseStatusException(UNAUTHORIZED, "Sin sesión");
        Usuario usuario;
        try {
            Jwt jwt = tokens.leer(refreshToken);
            usuario = usuarios.findById(jwt.getSubject()).orElseThrow();
            if (!"refresh".equals(jwt.getClaimAsString("type")) || TokenService.version(jwt) != usuario.getTokenVersion())
                throw new IllegalArgumentException("Sesión revocada");
        } catch (RuntimeException e) {
            throw new ResponseStatusException(UNAUTHORIZED, "La sesión expiró; inicia sesión nuevamente");
        }
        usuario.invalidarTokens();
        return emitir(usuario);
    }

    public void cerrarSesion(String usuarioId) { usuarioService.buscar(usuarioId).invalidarTokens(); }

    private SesionEmitida emitir(Usuario usuario) {
        return new SesionEmitida(tokens.tokenAcceso(usuario), tokens.tokenRefresh(usuario), usuarioService.aDto(usuario));
    }
}
