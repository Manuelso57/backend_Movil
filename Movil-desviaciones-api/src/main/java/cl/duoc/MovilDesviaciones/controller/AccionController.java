package cl.duoc.MovilDesviaciones.controller;

import cl.duoc.MovilDesviaciones.dto.AccionRequest;
import cl.duoc.MovilDesviaciones.model.Accion;
import cl.duoc.MovilDesviaciones.repository.AccionRepository;
import cl.duoc.MovilDesviaciones.repository.DesviacionRepository;
import cl.duoc.MovilDesviaciones.util.Fechas;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/acciones")
public class AccionController {

    private final AccionRepository acciones;
    private final DesviacionRepository desviaciones;

    public AccionController(AccionRepository acciones, DesviacionRepository desviaciones) {
        this.acciones = acciones;
        this.desviaciones = desviaciones;
    }

    @GetMapping
    public List<Accion> listar(@RequestParam(required = false) Long desviacionId) {
        if (desviacionId != null) {
            return acciones.findByDesviacionIdOrderByFechaHoraAsc(desviacionId);
        }
        return acciones.findAllByOrderByFechaHoraAsc();
    }

    @GetMapping("/{id}")
    public Accion obtener(@PathVariable Long id) {
        return acciones.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La acción no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Accion registrar(@Valid @RequestBody AccionRequest solicitud) {
        if (!desviaciones.existsById(solicitud.desviacionId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La desviación indicada no existe");
        }
        Accion accion = new Accion();
        accion.setDesviacionId(solicitud.desviacionId());
        accion.setUsuarioId(solicitud.usuarioId());
        accion.setDescripcion(solicitud.descripcion().trim());
        accion.setFechaHora(
                solicitud.fechaHora() == null || solicitud.fechaHora().isBlank()
                        ? Fechas.ahora()
                        : solicitud.fechaHora());
        accion.setFotoRuta(solicitud.fotoRuta());
        return acciones.save(accion);
    }
}
