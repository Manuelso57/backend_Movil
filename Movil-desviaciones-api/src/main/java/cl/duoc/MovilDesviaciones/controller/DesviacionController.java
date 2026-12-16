package cl.duoc.MovilDesviaciones.controller;

import cl.duoc.MovilDesviaciones.dto.CambioEstadoRequest;
import cl.duoc.MovilDesviaciones.dto.DesviacionRequest;
import cl.duoc.MovilDesviaciones.model.Desviacion;
import cl.duoc.MovilDesviaciones.repository.AccionRepository;
import cl.duoc.MovilDesviaciones.repository.DesviacionRepository;
import cl.duoc.MovilDesviaciones.util.Fechas;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/desviaciones")
public class DesviacionController {

    private final DesviacionRepository desviaciones;
    private final AccionRepository acciones;

    public DesviacionController(DesviacionRepository desviaciones, AccionRepository acciones) {
        this.desviaciones = desviaciones;
        this.acciones = acciones;
    }

    @GetMapping
    public List<Desviacion> listar(
            @RequestParam(required = false) Long puntoId,
            @RequestParam(required = false) String estado) {
        if (puntoId != null) {
            return desviaciones.findByPuntoIdOrderByFechaDeteccionDesc(puntoId);
        }
        if (estado != null) {
            return desviaciones.findByEstadoOrderByFechaDeteccionDesc(estado);
        }
        return desviaciones.findAllByOrderByFechaDeteccionDesc();
    }

    @GetMapping("/{id}")
    public Desviacion obtener(@PathVariable Long id) {
        return desviaciones.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La desviación no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Desviacion crear(@Valid @RequestBody DesviacionRequest solicitud) {
        if (desviaciones.existsByAlertaIdAndEstadoNot(solicitud.alertaId(), "RESUELTA")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe una desviación abierta para esta alerta");
        }
        Desviacion desviacion = new Desviacion();
        desviacion.setAlertaId(solicitud.alertaId());
        desviacion.setPuntoId(solicitud.puntoId());
        desviacion.setDescripcion(solicitud.descripcion());
        desviacion.setEstado("PENDIENTE");
        desviacion.setFechaDeteccion(
                solicitud.fechaDeteccion() == null || solicitud.fechaDeteccion().isBlank()
                        ? Fechas.ahora()
                        : solicitud.fechaDeteccion());
        return desviaciones.save(desviacion);
    }

    @PutMapping("/{id}/estado")
    public Desviacion cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest solicitud) {
        Desviacion desviacion = obtener(id);
        desviacion.setEstado(solicitud.estado());
        if ("EN_GESTION".equals(solicitud.estado()) && solicitud.responsableId() != null) {
            desviacion.setResponsableId(solicitud.responsableId());
        }
        return desviaciones.save(desviacion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        Desviacion desviacion = obtener(id);
        if (!"PENDIENTE".equals(desviacion.getEstado()) || acciones.existsByDesviacionId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se puede eliminar una desviación pendiente y sin acciones registradas");
        }
        desviaciones.delete(desviacion);
    }
}
