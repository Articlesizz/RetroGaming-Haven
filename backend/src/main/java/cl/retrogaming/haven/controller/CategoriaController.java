package cl.retrogaming.haven.controller;

import cl.retrogaming.haven.dto.CategoriaDto;
import cl.retrogaming.haven.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categorías", description = "Géneros de videojuegos. Lectura pública; escritura solo admin.")
public class CategoriaController {
    private final CategoriaService servicio;

    public CategoriaController(CategoriaService servicio) { this.servicio = servicio; }

    @GetMapping
    @Operation(summary = "Listar categorías")
    public List<CategoriaDto> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una categoría")
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    public CategoriaDto obtener(@PathVariable String id) { return servicio.obtener(id); }

    @PostMapping
    @Operation(summary = "Crear categoría (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "201", description = "Creada")
    @ApiResponse(responseCode = "409", description = "Nombre repetido")
    public ResponseEntity<CategoriaDto> crear(@Valid @RequestBody CategoriaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar categoría (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public CategoriaDto actualizar(@PathVariable String id, @Valid @RequestBody CategoriaDto datos) { return servicio.actualizar(id, datos); }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Eliminada")
    @ApiResponse(responseCode = "409", description = "La categoría todavía tiene productos")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
