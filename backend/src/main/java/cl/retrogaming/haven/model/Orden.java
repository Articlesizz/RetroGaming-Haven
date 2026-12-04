package cl.retrogaming.haven.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Pedido de un usuario. Tiene una o más líneas (DetalleOrden) y los totales los calcula el servidor. */
@Entity
@Table(name = "ordenes")
public class Orden {
    /** Lo genera el navegador al intentar pagar: reenviar el mismo id no duplica el pedido (idempotencia). */
    @Id @Column(length = 100)
    private String id;
    @Column(nullable = false, length = 40)
    private String codigo;

    /** Puede ser null: una compra como invitado no tiene cuenta asociada. */
    @ManyToOne(optional = true)
    @JoinColumn(name = "usuario_id", nullable = true)
    private Usuario usuario;

    @Column(name = "cliente_nombre", length = 80) private String clienteNombre;
    @Column(name = "cliente_apellido", length = 80) private String clienteApellido;
    @Column(name = "cliente_email", length = 120) private String clienteEmail;
    @Embedded
    private DireccionEntrega direccion;

    @Enumerated(EnumType.STRING) @Column(name = "tipo_entrega", nullable = false, length = 20)
    private TipoEntrega tipoEntrega = TipoEntrega.RETIRO;
    @Column(nullable = false) private int subtotal;
    @Column(name = "costo_despacho", nullable = false) private int costoDespacho;
    @Column(nullable = false) private int total;
    @Column(nullable = false, length = 20) private String estado = "pagado";
    @Column(name = "pago_proveedor", length = 60) private String pagoProveedor;
    @Column(name = "pago_codigo", length = 60) private String pagoCodigo;
    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion = Instant.now();

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<DetalleOrden> detalles = new ArrayList<>();

    protected Orden() { }
    public Orden(String id, Usuario usuario) {
        this.id = id;
        this.usuario = usuario;
        this.codigo = "ORDER-" + id.substring(Math.max(0, id.length() - 8)).toUpperCase();
    }

    public void agregarDetalle(DetalleOrden detalle) { detalles.add(detalle); }

    /** Recalcula subtotal, despacho y total desde las líneas: el precio enviado por el navegador se ignora. */
    public void calcularTotales() {
        subtotal = detalles.stream().mapToInt(DetalleOrden::getSubtotal).sum();
        costoDespacho = tipoEntrega.costo();
        total = subtotal + costoDespacho;
    }

    public String getId() { return id; }
    public String getCodigo() { return codigo; }
    public Usuario getUsuario() { return usuario; }
    public String getClienteNombre() { return clienteNombre; }
    public String getClienteApellido() { return clienteApellido; }
    public String getClienteEmail() { return clienteEmail; }
    public void setCliente(String nombre, String apellido, String email) { clienteNombre = nombre; clienteApellido = apellido; clienteEmail = email; }
    public DireccionEntrega getDireccion() { return direccion; }
    public void setDireccion(DireccionEntrega direccion) { this.direccion = direccion; }
    public TipoEntrega getTipoEntrega() { return tipoEntrega; }
    public void setTipoEntrega(TipoEntrega tipoEntrega) { this.tipoEntrega = tipoEntrega; }
    public int getSubtotal() { return subtotal; }
    public int getCostoDespacho() { return costoDespacho; }
    public int getTotal() { return total; }
    public String getEstado() { return estado; }
    public String getPagoProveedor() { return pagoProveedor; }
    public String getPagoCodigo() { return pagoCodigo; }
    public void setPago(String proveedor, String codigo) { pagoProveedor = proveedor; pagoCodigo = codigo; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public List<DetalleOrden> getDetalles() { return detalles; }
}
