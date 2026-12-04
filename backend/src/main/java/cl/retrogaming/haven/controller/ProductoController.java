package cl.retrogaming.haven.controller;

import cl.retrogaming.haven.dto.ProductoDto;
import cl.retrogaming.haven.service.ProductoService;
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
@RequestMapping("/api/products")
@Tag(name = "Productos", description = "Catálogo de videojuegos. Lectura pública; crear, editar y eliminar solo para admin.")
public class ProductoController {
    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) { this.servicio = servicio; }

    @GetMapping
    @Operation(summary = "Listar videojuegos", description = "Devuelve todo el catálogo con precio, stock y categoría.")
    public List<ProductoDto> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un videojuego")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ProductoDto obtener(@PathVariable String id) { return servicio.obtener(id); }

    @PostMapping
    @Operation(summary = "Crear videojuego (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente")
    @ApiResponse(responseCode = "403", description = "La cuenta no es administradora")
    public ResponseEntity<ProductoDto> crear(@Valid @RequestBody ProductoDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar videojuego (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public ProductoDto actualizar(@PathVariable String id, @Valid @RequestBody ProductoDto datos) { return servicio.actualizar(id, datos); }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar videojuego (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "409", description = "El producto ya tiene pedidos asociados")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
