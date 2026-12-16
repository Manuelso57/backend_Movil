package cl.duoc.Movil.repository;

import cl.duoc.Movil.model.PuntoMedicion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuntoRepository extends JpaRepository<PuntoMedicion, Long> {

    List<PuntoMedicion> findByGranjaId(Long granjaId);

    boolean existsByGranjaId(Long granjaId);
}
