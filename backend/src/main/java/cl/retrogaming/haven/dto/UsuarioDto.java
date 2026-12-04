package cl.retrogaming.haven.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos de una cuenta. "password" solo se acepta de entrada (WRITE_ONLY): nunca aparece en una respuesta.
 * Las reglas (largo mínimo, correo válido, duplicados) se validan en UsuarioService porque cambian entre crear y editar.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Usuario")
public record UsuarioDto(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY) String id,
    @Schema(example = "comprador") String username,
    @Schema(example = "comprador@correo.cl") String email,
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, example = "password123") String password,
    @Schema(example = "cliente", allowableValues = {"admin", "vendedor", "cliente"}) String role,
    String run,
    String name,
    String lastName,
    @Schema(example = "2000-05-20") String birthDate,
    String phone,
    String imagen,
    String street,
    String department,
    String region,
    String comuna,
    String notes,
    @Schema(accessMode = Schema.AccessMode.READ_ONLY) String createdAt) { }
