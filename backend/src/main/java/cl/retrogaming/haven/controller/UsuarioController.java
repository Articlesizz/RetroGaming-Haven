package cl.retrogaming.haven.controller;

import cl.retrogaming.haven.dto.UsuarioDto;
import cl.retrogaming.haven.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuarios", description = "Administración de cuentas. Todas las rutas requieren rol admin.")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) { this.servicio = servicio; }

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Nunca expone contraseñas ni hashes.")
    public List<UsuarioDto> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un usuario")
    public UsuarioDto obtener(@PathVariable String id) { return servicio.obtener(id); }

    @PostMapping
    @Operation(summary = "Crear usuario con rol", description = "Contraseña mínima de 8 caracteres; se guarda con BCrypt.")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "409", description = "Usuario o correo ya registrado")
    public ResponseEntity<UsuarioDto> crear(@RequestBody UsuarioDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar usuario", description = "No permite dejar el sistema sin administradores.")
    public UsuarioDto actualizar(@PathVariable String id, @RequestBody UsuarioDto datos) { return servicio.actualizar(id, datos); }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "409", description = "Último administrador o usuario con pedidos")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
