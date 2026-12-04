package cl.retrogaming.haven.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/** Documentación Swagger: http://localhost:8080/swagger-ui/index.html (botón "Authorize" para probar con un JWT). */
@Configuration
@OpenAPIDefinition(
    info = @Info(title = "RetroGaming Haven API", version = "1.0",
        description = "API REST de la tienda de videojuegos: catálogo, categorías, usuarios, pedidos y autenticación JWT."),
    servers = @Server(url = "http://localhost:8080", description = "Servidor local"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT",
    description = "Pegue el accessToken obtenido en POST /api/auth/login")
public class OpenApiConfig { }
