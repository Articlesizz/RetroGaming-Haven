package cl.retrogaming.haven.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Pedido con sus líneas y totales calculados por el servidor (mismo formato que usaba la boleta de React). */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Orden")
public record OrdenDto(
    String id,
    @Schema(example = "ORDER-AB12CD34") String code,
    String customerId,
    Cliente customer,
    Direccion address,
    List<Linea> lines,
    Entrega delivery,
    int subtotal,
    int deliveryCost,
    int total,
    @Schema(example = "pagado") String status,
    Pago payment,
    String createdAt) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Cliente(String name, String lastName, String email) { }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Direccion(String street, String department, String region, String comuna, String notes) { }

    /** En la solicitud solo se leen productId y quantity; el precio siempre lo toma el servidor. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Linea(String productId, String nombre, String imagen, Integer unitPrice, Integer quantity, Integer subtotal) { }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Entrega(@Schema(example = "retiro", allowableValues = {"retiro", "despacho"}) String type, String label, Integer cost) { }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Pago(String provider, String code) { }
}
