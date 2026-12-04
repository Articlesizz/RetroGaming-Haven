package cl.retrogaming.haven.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Datos que envía el checkout. Los montos que traiga el navegador no se usan. */
@Schema(name = "OrdenRequest")
public record OrdenRequest(
    @NotBlank(message = "El id del pedido es obligatorio") @Size(max = 100) @Schema(example = "pedido-123") String id,
    OrdenDto.Cliente customer,
    OrdenDto.Direccion address,
    @NotEmpty(message = "El carrito está vacío") List<OrdenDto.Linea> lines,
    OrdenDto.Entrega delivery,
    OrdenDto.Pago payment) { }
