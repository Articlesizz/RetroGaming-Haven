package cl.retrogaming.haven.service;

import cl.retrogaming.haven.dto.ProductoDto;
import cl.retrogaming.haven.model.Categoria;
import cl.retrogaming.haven.model.Producto;
import cl.retrogaming.haven.repository.CategoriaRepository;
import cl.retrogaming.haven.repository.DetalleOrdenRepository;
import cl.retrogaming.haven.repository.ProductoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DetalleOrdenRepository detalles;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias, DetalleOrdenRepository detalles) {
        this.productos = productos;
        this.categorias = categorias;
        this.detalles = detalles;
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar() { return productos.findAll().stream().map(this::aDto).toList(); }

    @Transactional(readOnly = true)
    public ProductoDto obtener(String id) { return aDto(buscar(id)); }

    Producto buscar(String id) {
        return productos.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Producto no encontrado"));
    }

    public ProductoDto crear(ProductoDto datos) {
        String id = UUID.randomUUID().toString();
        if (!Textos.vacio(datos.codigo())) {
            id = datos.codigo().trim();
            if (productos.existsById(id)) throw new ResponseStatusException(CONFLICT, "Ya existe un producto con el código " + id);
        }
        Producto producto = new Producto(id);
        aplicar(producto, datos);
        producto.setRating(datos.rating());
        return aDto(productos.save(producto));
    }

    /** El formulario de React envía el producto completo, por eso se reemplazan todos los campos editables. */
    public ProductoDto actualizar(String id, ProductoDto datos) {
        Producto producto = buscar(id);
        aplicar(producto, datos);
        if (datos.rating() != null) producto.setRating(datos.rating());
        return aDto(producto);
    }

    /** Integridad referencial: un juego que ya aparece en boletas no se borra (se puede dejar en stock 0 / Agotado). */
    public void eliminar(String id) {
        Producto producto = buscar(id);
        if (detalles.existsByProducto_Id(id))
            throw new ResponseStatusException(CONFLICT, "El producto tiene pedidos asociados; déjalo en stock 0 en vez de eliminarlo");
        productos.delete(producto);
    }

    private void aplicar(Producto p, ProductoDto d) {
        Categoria categoria = categorias.findById(d.categoryId().trim())
            .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "La categoría indicada no existe"));
        p.setCodigo(Textos.vacio(d.codigo()) ? null : d.codigo().trim());
        p.setNombre(d.nombre().trim());
        p.setDescripcion(Textos.limpio(d.descripcion()));
        p.setCategoria(categoria);
        p.setPrecioNuevo(d.precioNuevo());
        p.setPrecioDescuento(d.precioDescuento());
        p.setStock(d.stock());
        p.setStockCritico(d.stockCritico() == null ? 5 : d.stockCritico());
        p.setDisponibilidad(Textos.vacio(d.disponibilidad()) ? (d.stock() > 0 ? "Disponible" : "Agotado") : d.disponibilidad().trim());
        p.setImagen(Textos.vacio(d.imagen()) ? null : d.imagen());
        p.setPlataformas(d.plataformas());
        p.setAnio(d.anio());
        p.setClasificacion(d.clasificacion());
        p.setDesarrollador(Textos.limpio(d.desarrollador()));
        p.setDetalle(Textos.limpio(d.detalle()));
    }

    public ProductoDto aDto(Producto p) {
        return new ProductoDto(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getCategoria().getId(),
            p.getPrecioNuevo(), p.getPrecioDescuento(), p.getStock(), p.getStockCritico(), p.getDisponibilidad(), p.getImagen(),
            p.getVistas(), p.getFechaCreacion().toString(), List.copyOf(p.getPlataformas()), p.getAnio(), p.getRating(),
            p.getClasificacion(), p.getDesarrollador(), p.getDetalle());
    }
}
