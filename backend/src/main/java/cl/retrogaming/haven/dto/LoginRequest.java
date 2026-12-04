package cl.retrogaming.haven.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(@Schema(example = "admin") String username, @Schema(example = "********") String password) { }
