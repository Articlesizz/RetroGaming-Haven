package cl.retrogaming.haven.controller;

import org.springframework.security.core.Authentication;

/** Lectura del usuario autenticado a partir del JWT validado por Spring Security. */
final class Autenticados {
    private Autenticados() { }

    static String id(Authentication auth) { return auth == null ? null : auth.getName(); }

    static boolean esAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
