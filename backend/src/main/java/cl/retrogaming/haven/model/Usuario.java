package cl.retrogaming.haven.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/** Cuenta de la tienda. La contraseña solo se guarda como hash BCrypt. */
@Entity
@Table(name = "usuarios", uniqueConstraints = {
    @UniqueConstraint(name = "uk_usuarios_username", columnNames = "username"),
    @UniqueConstraint(name = "uk_usuarios_email", columnNames = "email")})
public class Usuario {
    @Id @Column(length = 60)
    private String id;
    @Column(nullable = false, length = 60)
    private String username;
    @Column(nullable = false, length = 120)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Rol rol = Rol.CLIENTE;
    /** Se incrementa al cerrar sesión, renovar o cambiar contraseña: invalida los JWT emitidos antes. */
    @Column(name = "token_version", nullable = false)
    private long tokenVersion;

    @Column(length = 15) private String run;
    @Column(length = 80) private String nombre;
    @Column(length = 80) private String apellido;
    @Column(name = "fecha_nacimiento") private LocalDate fechaNacimiento;
    @Column(length = 30) private String telefono;
    @Lob private String imagen;
    @Column(length = 150) private String calle;
    @Column(length = 80) private String departamento;
    @Column(length = 80) private String region;
    @Column(length = 80) private String comuna;
    @Column(length = 500) private String notas;
    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion = Instant.now();

    protected Usuario() { }
    public Usuario(String id) { this.id = id; }

    public void invalidarTokens() { tokenVersion++; }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public long getTokenVersion() { return tokenVersion; }
    public String getRun() { return run; }
    public void setRun(String run) { this.run = run; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public Instant getFechaCreacion() { return fechaCreacion; }
}
