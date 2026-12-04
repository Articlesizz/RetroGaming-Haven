package cl.retrogaming.haven.service;

import cl.retrogaming.haven.dto.CategoriaDto;
import cl.retrogaming.haven.model.Categoria;
import cl.retrogaming.haven.repository.CategoriaRepository;
import cl.retrogaming.haven.repository.ProductoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listar() { return categorias.findAll().stream().map(this::aDto).toList(); }

    @Transactional(readOnly = true)
    public CategoriaDto obtener(String id) { return aDto(buscar(id)); }

    Categoria buscar(String id) {
        return categorias.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Categoría no encontrada"));
    }

    public CategoriaDto crear(CategoriaDto datos) {
        String nombre = datos.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) throw new ResponseStatusException(CONFLICT, "Ya existe una categoría con ese nombre");
        String slug = Textos.slug(nombre);
        String id = slug.isEmpty() || categorias.existsById("cat-" + slug) ? "cat-" + UUID.randomUUID() : "cat-" + slug;
        Categoria categoria = new Categoria(id);
        aplicar(categoria, datos);
        return aDto(categorias.save(categoria));
    }

    public CategoriaDto actualizar(String id, CategoriaDto datos) {
        Categoria categoria = buscar(id);
        if (categorias.existsByNombreIgnoreCaseAndIdNot(datos.nombre().trim(), id))
            throw new ResponseStatusException(CONFLICT, "Ya existe una categoría con ese nombre");
        aplicar(categoria, datos);
        return aDto(categoria);
    }

    /** Regla de negocio: no se borra un género que todavía tiene juegos asociados. */
    public void eliminar(String id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoria_Id(id)) throw new ResponseStatusException(CONFLICT, "La categoría contiene productos; muévelos o elimínalos primero");
        categorias.delete(categoria);
    }

    private void aplicar(Categoria categoria, CategoriaDto datos) {
        categoria.setNombre(datos.nombre().trim());
        categoria.setSlug(Textos.slug(datos.nombre()));
        categoria.setDescripcion(Textos.limpio(datos.descripcion()));
        categoria.setImagen(Textos.vacio(datos.imagen()) ? null : datos.imagen());
    }

    public CategoriaDto aDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre(), c.getSlug(), c.getDescripcion(), c.getImagen());
    }
}
