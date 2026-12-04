package cl.retrogaming.haven.repository;

import cl.retrogaming.haven.model.DetalleOrden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
    boolean existsByProducto_Id(String productoId);
}
