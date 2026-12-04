package cl.retrogaming.haven.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Producto tal como viaja entre React y la API. Los nombres de los campos JSON son los que ya usaba el frontend
 * (precio_nuevo, categoryId...), así el contrato no cambia aunque la tabla use nombres en español.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Producto")
public record ProductoDto(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1") String id,
    @Schema(description = "Código opcional; al crear pasa a ser el id") String codigo,
    @NotBlank(message = "El nombre es obligatorio") @Schema(example = "Hollow Knight") String nombre,
    String descripcion,
    @NotBlank(message = "La categoría es obligatoria") @Schema(example = "cat-plataforma") String categoryId,
    @JsonProperty("precio_nuevo") @NotNull(message = "El precio es obligatorio") @Min(value = 0, message = "El precio no puede ser negativo") @Schema(example = "1499") Integer precioNuevo,
    @JsonProperty("precio_descuento") @Min(value = 0, message = "El precio normal no puede ser negativo") @Schema(description = "Precio normal tachado", example = "1999") Integer precioDescuento,
    @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") @Schema(example = "24") Integer stock,
    @JsonProperty("stock_critico") @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico,
    @Schema(example = "Disponible") String disponibilidad,
    String imagen,
    @Schema(accessMode = Schema.AccessMode.READ_ONLY) Integer vistas,
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "2026-01-15") String createdAt,
    List<String> plataformas,
    Integer anio,
    Double rating,
    Integer clasificacion,
    String desarrollador,
    String detalle) { }
