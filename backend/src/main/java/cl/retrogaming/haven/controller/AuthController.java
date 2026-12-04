package cl.retrogaming.haven.controller;

import cl.retrogaming.haven.dto.LoginRequest;
import cl.retrogaming.haven.dto.SesionResponse;
import cl.retrogaming.haven.dto.UsuarioDto;
import cl.retrogaming.haven.service.AuthService;
import cl.retrogaming.haven.service.TokenService;
import cl.retrogaming.haven.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Login con JWT, registro de clientes, renovación por cookie HttpOnly y perfil propio.")
public class AuthController {
    private final AuthService auth;
    private final UsuarioService usuarios;
    private final TokenService tokens;

    public AuthController(AuthService auth, UsuarioService usuarios, TokenService tokens) {
        this.auth = auth;
        this.usuarios = usuarios;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve el JWT de acceso (15 min) y deja el refresh (7 días) en una cookie HttpOnly.")
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    public ResponseEntity<SesionResponse> login(@RequestBody LoginRequest datos) { return responder(auth.login(datos)); }

    @PostMapping("/register")
    @Operation(summary = "Registrar cliente", description = "El rol siempre es cliente. Inicia sesión automáticamente.")
    @ApiResponse(responseCode = "409", description = "Usuario o correo ya registrado")
    public ResponseEntity<SesionResponse> registrar(@RequestBody UsuarioDto datos) { return responder(auth.registrar(datos)); }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar sesión", description = "Usa la cookie haven_refresh y la rota. Así la sesión sobrevive a una recarga de página.")
    @ApiResponse(responseCode = "401", description = "Sin cookie, vencida o revocada")
    public ResponseEntity<SesionResponse> renovar(@CookieValue(name = TokenService.COOKIE_REFRESH, required = false) String refresh) {
        return responder(auth.renovar(refresh));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión", description = "Revoca todos los tokens del usuario y borra la cookie.", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> logout(Authentication autenticacion) {
        auth.cerrarSesion(Autenticados.id(autenticacion));
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, tokens.cookieBorrada().toString()).build();
    }

    @GetMapping("/me")
    @Operation(summary = "Ver mi perfil", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioDto yo(Authentication autenticacion) { return usuarios.obtener(Autenticados.id(autenticacion)); }

    @PutMapping("/me")
    @Operation(summary = "Editar mi perfil o contraseña", description = "No permite cambiar el rol.", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioDto actualizarYo(Authentication autenticacion, @RequestBody UsuarioDto datos) {
        return usuarios.actualizarPerfil(Autenticados.id(autenticacion), datos);
    }

    private ResponseEntity<SesionResponse> responder(AuthService.SesionEmitida sesion) {
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, tokens.cookieRefresh(sesion.refreshToken()).toString())
            .body(new SesionResponse(sesion.accessToken(), sesion.usuario()));
    }
}
