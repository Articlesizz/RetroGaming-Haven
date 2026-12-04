package cl.retrogaming.haven.controller;

import cl.retrogaming.haven.dto.OrdenDto;
import cl.retrogaming.haven.dto.OrdenRequest;
import cl.retrogaming.haven.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Órdenes", description = "Pedidos de compra. Requieren sesión; el cliente solo ve los suyos y el admin todos.")
@SecurityRequirement(name = "bearerAuth")
public class OrdenController {
    private final OrdenService servicio;

    public OrdenController(OrdenService servicio) { this.servicio = servicio; }

    @GetMapping
    @Operation(summary = "Listar pedidos (propios o todos si es admin)")
    public List<OrdenDto> listar(Authentication auth) {
        return servicio.listar(Autenticados.id(auth), Autenticados.esAdmin(auth));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un pedido")
    @ApiResponse(responseCode = "403", description = "El pedido es de otro usuario")
    public OrdenDto obtener(@PathVariable String id, Authentication auth) {
        return servicio.obtener(id, Autenticados.id(auth), Autenticados.esAdmin(auth));
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Registrar pedido (permite invitado)",
        description = "Valida stock, toma el precio vigente de la base de datos, descuenta stock y calcula totales. "
            + "Si no se envía un JWT, el pedido queda como invitado. "
            + "Reenviar el mismo id devuelve el pedido existente (200) sin duplicarlo.")
    @ApiResponse(responseCode = "201", description = "Pedido creado")
    @ApiResponse(responseCode = "200", description = "El pedido ya existía (reintento)")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente o cantidad inválida")
    public ResponseEntity<OrdenDto> crear(@Valid @RequestBody OrdenRequest datos, Authentication auth) {
        OrdenService.Resultado resultado = servicio.crear(datos, Autenticados.id(auth), Autenticados.esAdmin(auth));
        return ResponseEntity.status(resultado.creada() ? HttpStatus.CREATED : HttpStatus.OK).body(resultado.orden());
    }
}
