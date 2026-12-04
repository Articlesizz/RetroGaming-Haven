package cl.retrogaming.haven.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.CONFLICT;

/** Videojuego a la venta. Se relaciona con su categoría (muchos productos -> una categoría). */
@Entity
@Table(name = "productos")
public class Producto {
    @Id @Column(length = 60)
    private String id;
    @Column(length = 60)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(length = 2000)
    private String descripcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /** Precio de venta actual. */
    @Column(name = "precio_nuevo", nullable = false)
    private int precioNuevo;
    /** Precio normal tachado (si es mayor que el precio actual, el juego está en oferta). */
    @Column(name = "precio_descuento")
    private Integer precioDescuento;
    @Column(nullable = false)
    private int stock;
    @Column(name = "stock_critico", nullable = false)
    private int stockCritico = 5;
    @Column(nullable = false, length = 30)
    private String disponibilidad = "Disponible";
    @Lob
    private String imagen;
    @Column(nullable = false)
    private int vistas;
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion = LocalDate.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_plataformas", joinColumns = @JoinColumn(name = "producto_id"))
    @OrderColumn(name = "posicion")
    @Column(name = "plataforma", length = 40)
    private List<String> plataformas = new ArrayList<>();

    private Integer anio;
    private Double rating;
    private Integer clasificacion;
    @Column(length = 150)
    private String desarrollador;
    @Column(length = 4000)
    private String detalle;

    protected Producto() { }
    public Producto(String id) { this.id = id; }

    /**
     * Regla de negocio de la compra: la cantidad debe estar entre 1 y el stock disponible,
     * y los juegos gratuitos se limitan a una unidad por pedido. Si el stock llega a 0 el juego queda "Agotado".
     */
    public void descontarStock(int cantidad) {
        if (cantidad < 1 || cantidad > stock || (precioNuevo == 0 && cantidad != 1))
            throw new ResponseStatusException(CONFLICT, "Stock insuficiente o cantidad inválida para " + nombre + " (disponible: " + stock + ")");
        stock -= cantidad;
        if (stock == 0) disponibilidad = "Agotado";
    }

    public boolean stockCritico() { return stock <= stockCritico; }

    public String getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public int getPrecioNuevo() { return precioNuevo; }
    public void setPrecioNuevo(int precioNuevo) { this.precioNuevo = precioNuevo; }
    public Integer getPrecioDescuento() { return precioDescuento; }
    public void setPrecioDescuento(Integer precioDescuento) { this.precioDescuento = precioDescuento; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getStockCritico() { return stockCritico; }
    public void setStockCritico(int stockCritico) { this.stockCritico = stockCritico; }
    public String getDisponibilidad() { return disponibilidad; }
    public void setDisponibilidad(String disponibilidad) { this.disponibilidad = disponibilidad; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getVistas() { return vistas; }
    public void setVistas(int vistas) { this.vistas = vistas; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public List<String> getPlataformas() { return plataformas; }
    public void setPlataformas(List<String> plataformas) {
        this.plataformas.clear();
        if (plataformas != null) this.plataformas.addAll(plataformas);
    }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Integer getClasificacion() { return clasificacion; }
    public void setClasificacion(Integer clasificacion) { this.clasificacion = clasificacion; }
    public String getDesarrollador() { return desarrollador; }
    public void setDesarrollador(String desarrollador) { this.desarrollador = desarrollador; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}
