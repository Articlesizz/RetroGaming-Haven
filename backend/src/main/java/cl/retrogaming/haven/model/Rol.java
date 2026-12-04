package cl.retrogaming.haven.model;

import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

/** Roles del sistema. En JSON y en el JWT se usa el valor en minúsculas ("admin", "vendedor", "cliente"). */
public enum Rol {
    ADMIN("admin"), VENDEDOR("vendedor"), CLIENTE("cliente");

    private final String valor;
    Rol(String valor) { this.valor = valor; }
    public String valor() { return valor; }
    /** Autoridad que entiende Spring Security (hasRole("ADMIN") busca "ROLE_ADMIN"). */
    public String autoridad() { return "ROLE_" + name(); }

    public static Rol desde(String valor) {
        for (Rol rol : values()) if (rol.valor.equalsIgnoreCase(String.valueOf(valor).trim())) return rol;
        throw new ResponseStatusException(BAD_REQUEST, "Rol inválido: use admin, vendedor o cliente");
    }
}
