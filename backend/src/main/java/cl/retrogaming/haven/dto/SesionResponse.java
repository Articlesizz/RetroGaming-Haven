package cl.retrogaming.haven.dto;

/** Respuesta de login/registro/refresh: JWT de acceso (15 min) y datos públicos del usuario. El refresh viaja en cookie HttpOnly. */
public record SesionResponse(String accessToken, UsuarioDto user) { }
