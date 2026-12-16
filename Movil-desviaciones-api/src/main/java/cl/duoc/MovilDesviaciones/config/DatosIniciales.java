package cl.duoc.MovilDesviaciones.config;

import cl.duoc.MovilDesviaciones.model.Accion;
import cl.duoc.MovilDesviaciones.model.Desviacion;
import cl.duoc.MovilDesviaciones.repository.AccionRepository;
import cl.duoc.MovilDesviaciones.repository.DesviacionRepository;
import cl.duoc.MovilDesviaciones.util.Fechas;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements ApplicationRunner {

    private static final long ID_OPERARIO = 1L;
    private static final long ID_SUPERVISOR = 2L;

    private final DesviacionRepository desviaciones;
    private final AccionRepository acciones;

    public DatosIniciales(DesviacionRepository desviaciones, AccionRepository acciones) {
        this.desviaciones = desviaciones;
        this.acciones = acciones;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (desviaciones.count() > 0) {
            return;
        }

        Desviacion desviacion = new Desviacion();
        desviacion.setAlertaId(1L);
        desviacion.setPuntoId(2L);
        desviacion.setDescripcion("Galpón 2 - Bebederos: nivel crítico de cloro libre (0.1 ppm)");
        desviacion.setEstado("EN_GESTION");
        desviacion.setFechaDeteccion(Fechas.haceHoras(6));
        desviacion.setResponsableId(ID_SUPERVISOR);
        desviacion = desviaciones.save(desviacion);

        Accion revision = new Accion();
        revision.setDesviacionId(desviacion.getId());
        revision.setUsuarioId(ID_SUPERVISOR);
        revision.setDescripcion("Se revisa el dosificador de cloro");
        revision.setFechaHora(Fechas.haceHoras(5));
        acciones.save(revision);

        Accion ajuste = new Accion();
        ajuste.setDesviacionId(desviacion.getId());
        ajuste.setUsuarioId(ID_OPERARIO);
        ajuste.setDescripcion("Se ajusta la dosificación y se remide en 30 minutos");
        ajuste.setFechaHora(Fechas.haceHoras(4));
        acciones.save(ajuste);
    }
}
