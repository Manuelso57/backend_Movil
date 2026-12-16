package cl.duoc.MovilDesviaciones.repository;

import cl.duoc.MovilDesviaciones.model.Accion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccionRepository extends JpaRepository<Accion, Long> {

    List<Accion> findAllByOrderByFechaHoraAsc();

    List<Accion> findByDesviacionIdOrderByFechaHoraAsc(Long desviacionId);

    boolean existsByDesviacionId(Long desviacionId);
}
