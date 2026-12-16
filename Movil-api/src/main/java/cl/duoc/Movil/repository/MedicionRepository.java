package cl.duoc.Movil.repository;

import cl.duoc.Movil.model.Medicion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {

    List<Medicion> findAllByOrderByFechaHoraDesc();

    List<Medicion> findByPuntoIdOrderByFechaHoraDesc(Long puntoId);

    boolean existsByPuntoId(Long puntoId);
}
