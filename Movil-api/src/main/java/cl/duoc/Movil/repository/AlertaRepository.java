package cl.duoc.Movil.repository;

import cl.duoc.Movil.model.Alerta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByActiva(boolean activa);

    List<Alerta> findByPuntoIdAndActivaTrue(Long puntoId);
}
