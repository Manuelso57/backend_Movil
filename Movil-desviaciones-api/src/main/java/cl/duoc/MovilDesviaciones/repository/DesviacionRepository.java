package cl.duoc.MovilDesviaciones.repository;

import cl.duoc.MovilDesviaciones.model.Desviacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DesviacionRepository extends JpaRepository<Desviacion, Long> {

    List<Desviacion> findAllByOrderByFechaDeteccionDesc();

    List<Desviacion> findByPuntoIdOrderByFechaDeteccionDesc(Long puntoId);

    List<Desviacion> findByEstadoOrderByFechaDeteccionDesc(String estado);

    boolean existsByAlertaIdAndEstadoNot(Long alertaId, String estado);
}
