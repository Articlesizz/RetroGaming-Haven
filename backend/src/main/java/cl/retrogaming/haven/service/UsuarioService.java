package cl.retrogaming.haven.service;

import cl.retrogaming.haven.dto.UsuarioDto;
import cl.retrogaming.haven.model.Rol;
import cl.retrogaming.haven.model.Usuario;
import cl.retrogaming.haven.repository.OrdenRepository;
import cl.retrogaming.haven.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** Reglas de cuentas: correo y usuario únicos, contraseña de 8+ caracteres con BCrypt y siempre al menos un administrador. */
@Service
@Transactional
public class UsuarioService {
    private static final String CORREO = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    private final UsuarioRepository usuarios;
    private final OrdenRepository ordenes;
    private final PasswordEncoder passwords;

    public UsuarioService(UsuarioRepository usuarios, OrdenRepository ordenes, PasswordEncoder passwords) {
        this.usuarios = usuarios;
        this.ordenes = ordenes;
        this.passwords = passwords;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() { return usuarios.findAll().stream().map(this::aDto).toList(); }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(String id) { return aDto(buscar(id)); }

    public Usuario buscar(String id) {
        return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Usuario no encontrado"));
    }

    /** Registro público: el rol siempre es cliente, aunque el navegador envíe otro. */
    public Usuario registrar(UsuarioDto datos) { return crearCuenta(datos, Rol.CLIENTE); }

    /** Alta hecha por un administrador (puede elegir el rol). */
    public UsuarioDto crear(UsuarioDto datos) {
        return aDto(crearCuenta(datos, Rol.desde(datos.role() == null ? "cliente" : datos.role())));
    }

    private Usuario crearCuenta(UsuarioDto datos, Rol rol) {
        String username = Textos.limpio(datos.username());
        String email = correo(datos.email());
        if (username == null || username.length() < 3) throw new ResponseStatusException(BAD_REQUEST, "El usuario debe tener al menos 3 caracteres");
        if (email == null || !email.matches(CORREO)) throw new ResponseStatusException(BAD_REQUEST, "Correo inválido");
        validarPassword(datos.password());
        if (usuarios.existsByUsername(username) || usuarios.existsByEmail(email))
            throw new ResponseStatusException(CONFLICT, "Usuario o correo ya registrado");
        Usuario usuario = new Usuario(UUID.randomUUID().toString());
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setRol(rol);
        usuario.setPasswordHash(passwords.encode(datos.password()));
        aplicarPerfil(usuario, datos);
        return usuarios.save(usuario);
    }

    /** Edición por administrador: puede cambiar usuario, correo, rol y contraseña. */
    public UsuarioDto actualizar(String id, UsuarioDto datos) {
        Usuario usuario = buscar(id);
        if (datos.username() != null) {
            String username = datos.username().trim();
            if (username.length() < 3) throw new ResponseStatusException(BAD_REQUEST, "El usuario debe tener al menos 3 caracteres");
            if (!username.equals(usuario.getUsername()) && usuarios.existsByUsername(username))
                throw new ResponseStatusException(CONFLICT, "Usuario ya registrado");
            usuario.setUsername(username);
        }
        if (datos.role() != null) {
            Rol nuevoRol = Rol.desde(datos.role());
            if (usuario.getRol() == Rol.ADMIN && nuevoRol != Rol.ADMIN && usuarios.countByRol(Rol.ADMIN) <= 1)
                throw new ResponseStatusException(CONFLICT, "No se puede quitar el rol al último administrador");
            if (nuevoRol != usuario.getRol()) usuario.invalidarTokens(); // el JWT anterior llevaba el rol viejo
            usuario.setRol(nuevoRol);
        }
        actualizarComun(usuario, datos);
        return aDto(usuario);
    }

    /** Perfil propio (/api/auth/me): el usuario no puede cambiar su rol ni su nombre de usuario. */
    public UsuarioDto actualizarPerfil(String id, UsuarioDto datos) {
        Usuario usuario = buscar(id);
        actualizarComun(usuario, datos);
        return aDto(usuario);
    }

    private void actualizarComun(Usuario usuario, UsuarioDto datos) {
        if (datos.email() != null) {
            String email = correo(datos.email());
            if (!email.matches(CORREO)) throw new ResponseStatusException(BAD_REQUEST, "Correo inválido");
            if (!email.equals(usuario.getEmail()) && usuarios.existsByEmail(email))
                throw new ResponseStatusException(CONFLICT, "Correo ya registrado");
            usuario.setEmail(email);
        }
        if (!Textos.vacio(datos.password())) {
            validarPassword(datos.password());
            usuario.setPasswordHash(passwords.encode(datos.password()));
            usuario.invalidarTokens(); // cambiar la contraseña cierra las otras sesiones
        }
        aplicarPerfil(usuario, datos);
    }

    public void eliminar(String id) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMIN && usuarios.countByRol(Rol.ADMIN) <= 1)
            throw new ResponseStatusException(CONFLICT, "No se puede eliminar al último administrador");
        if (ordenes.existsByUsuario_Id(id))
            throw new ResponseStatusException(CONFLICT, "El usuario tiene pedidos registrados y no se puede eliminar");
        usuarios.delete(usuario);
    }

    /** Copia los datos de perfil; un campo ausente (null) conserva el valor guardado. */
    private void aplicarPerfil(Usuario u, UsuarioDto d) {
        if (d.run() != null) u.setRun(d.run().trim());
        if (d.name() != null) u.setNombre(d.name().trim());
        if (d.lastName() != null) u.setApellido(d.lastName().trim());
        if (d.birthDate() != null) u.setFechaNacimiento(fecha(d.birthDate()));
        if (d.phone() != null) u.setTelefono(d.phone().trim());
        if (d.imagen() != null) u.setImagen(d.imagen().isBlank() ? null : d.imagen());
        if (d.street() != null) u.setCalle(d.street().trim());
        if (d.department() != null) u.setDepartamento(d.department().trim());
        if (d.region() != null) u.setRegion(d.region().trim());
        if (d.comuna() != null) u.setComuna(d.comuna().trim());
        if (d.notes() != null) u.setNotas(d.notes().trim());
    }

    private static LocalDate fecha(String valor) {
        if (valor.isBlank()) return null;
        try { return LocalDate.parse(valor.trim()); }
        catch (DateTimeParseException e) { throw new ResponseStatusException(BAD_REQUEST, "Fecha de nacimiento inválida (use AAAA-MM-DD)"); }
    }

    private static String correo(String valor) { return valor == null ? null : valor.trim().toLowerCase(); }

    private static void validarPassword(String password) {
        if (password == null || password.length() < 8) throw new ResponseStatusException(BAD_REQUEST, "La contraseña debe tener al menos 8 caracteres");
    }

    /** Respuesta segura: nunca incluye el hash de la contraseña. */
    public UsuarioDto aDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getUsername(), u.getEmail(), null, u.getRol().valor(), u.getRun(), u.getNombre(),
            u.getApellido(), u.getFechaNacimiento() == null ? null : u.getFechaNacimiento().toString(), u.getTelefono(),
            u.getImagen(), u.getCalle(), u.getDepartamento(), u.getRegion(), u.getComuna(), u.getNotas(),
            u.getFechaCreacion().toString());
    }
}
