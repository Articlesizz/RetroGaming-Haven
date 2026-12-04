package cl.retrogaming.haven.repository;

import cl.retrogaming.haven.model.Rol;
import cl.retrogaming.haven.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    long countByRol(Rol rol);
}
