package cl.retrogaming.haven.repository;

import cl.retrogaming.haven.model.Orden;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, String> {
    List<Orden> findAllByOrderByFechaCreacionAsc();
    List<Orden> findByUsuario_IdOrderByFechaCreacionAsc(String usuarioId);
    boolean existsByUsuario_Id(String usuarioId);
}
