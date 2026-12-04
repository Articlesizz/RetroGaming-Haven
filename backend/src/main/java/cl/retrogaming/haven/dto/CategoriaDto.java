package cl.retrogaming.haven.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Categoria")
public record CategoriaDto(
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "cat-rpg") String id,
    @NotBlank(message = "El nombre es obligatorio") @Size(max = 80, message = "El nombre admite hasta 80 caracteres") @Schema(example = "RPG") String nombre,
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "rpg") String slug,
    @Size(max = 500, message = "La descripción admite hasta 500 caracteres") String descripcion,
    String imagen) { }
