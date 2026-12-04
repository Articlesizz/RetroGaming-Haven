package cl.retrogaming.haven.model;

/** Modalidad de entrega de un pedido. El costo lo fija el servidor, nunca el navegador. */
public enum TipoEntrega {
    RETIRO("retiro", "Retiro en tienda", 0),
    DESPACHO("despacho", "Despacho a domicilio", 2990);

    private final String valor;
    private final String etiqueta;
    private final int costo;
    TipoEntrega(String valor, String etiqueta, int costo) { this.valor = valor; this.etiqueta = etiqueta; this.costo = costo; }
    public String valor() { return valor; }
    public String etiqueta() { return etiqueta; }
    public int costo() { return costo; }

    /** Cualquier valor distinto de "despacho" se trata como retiro (sin costo). */
    public static TipoEntrega desde(String valor) { return "despacho".equalsIgnoreCase(valor) ? DESPACHO : RETIRO; }
}
