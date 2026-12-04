package cl.retrogaming.haven.model;

import jakarta.persistence.*;

/** Género de videojuego (Aventura, RPG, Shooter...). Un producto pertenece a una categoría. */
@Entity
@Table(name = "categorias")
public class Categoria {
    @Id @Column(length = 60)
    private String id;
    @Column(nullable = false, unique = true, length = 80)
    private String nombre;
    @Column(nullable = false, length = 80)
    private String slug;
    @Column(length = 500)
    private String descripcion;
    @Lob
    private String imagen;

    protected Categoria() { }
    public Categoria(String id) { this.id = id; }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}
