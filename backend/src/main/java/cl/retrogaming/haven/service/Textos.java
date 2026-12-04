package cl.retrogaming.haven.service;

import java.text.Normalizer;

/** Utilidades de texto compartidas por los servicios. */
final class Textos {
    private Textos() { }

    static String limpio(String valor) { return valor == null ? null : valor.trim(); }

    static boolean vacio(String valor) { return valor == null || valor.isBlank(); }

    /** "Battle Royale" -> "battle-royale" (igual que slugify() del frontend). */
    static String slug(String texto) {
        String base = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return base.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
