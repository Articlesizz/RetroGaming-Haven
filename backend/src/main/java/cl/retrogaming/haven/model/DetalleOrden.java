package cl.retrogaming.haven.model;

import jakarta.persistence.*;

/** Línea de una orden: qué producto, cuántas unidades y a qué precio se vendió. */
@Entity
@Table(name = "detalle_orden")
public class DetalleOrden {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    /** Nombre al momento de la compra (la boleta no cambia si después se renombra el juego). */
    @Column(name = "nombre_producto", nullable = false, length = 150)
    private String nombreProducto;
    @Column(nullable = false) private int cantidad;
    @Column(name = "precio_unitario", nullable = false) private int precioUnitario;
    @Column(nullable = false) private int subtotal;

    protected DetalleOrden() { }
    public DetalleOrden(Orden orden, Producto producto, int cantidad) {
        this.orden = orden;
        this.producto = producto;
        this.nombreProducto = producto.getNombre();
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecioNuevo();
        this.subtotal = cantidad * precioUnitario;
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public Producto getProducto() { return producto; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public int getPrecioUnitario() { return precioUnitario; }
    public int getSubtotal() { return subtotal; }
}
