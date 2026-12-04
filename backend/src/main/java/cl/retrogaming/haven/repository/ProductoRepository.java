package cl.retrogaming.haven.repository;

import cl.retrogaming.haven.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    boolean existsByCategoria_Id(String categoriaId);

    /** Bloquea la fila del producto mientras se descuenta stock: dos compras simultáneas no venden la misma unidad. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") String id);
}
