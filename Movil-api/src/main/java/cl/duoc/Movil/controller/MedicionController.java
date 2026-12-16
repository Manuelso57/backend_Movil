package cl.duoc.Movil.controller;

import cl.duoc.Movil.dto.MedicionRequest;
import cl.duoc.Movil.dto.ResultadoMedicion;
import cl.duoc.Movil.model.Medicion;
import cl.duoc.Movil.repository.MedicionRepository;
import cl.duoc.Movil.service.MonitoreoService;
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
@RequestMapping("/api/mediciones")
public class MedicionController {

    private final MedicionRepository mediciones;
    private final MonitoreoService servicio;

    public MedicionController(MedicionRepository mediciones, MonitoreoService servicio) {
        this.mediciones = mediciones;
        this.servicio = servicio;
    }

    @GetMapping
    public List<Medicion> listar(@RequestParam(required = false) Long puntoId) {
        if (puntoId != null) {
            return mediciones.findByPuntoIdOrderByFechaHoraDesc(puntoId);
        }
        return mediciones.findAllByOrderByFechaHoraDesc();
    }

    @GetMapping("/{id}")
    public Medicion obtener(@PathVariable Long id) {
        return mediciones.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La medición no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResultadoMedicion registrar(@Valid @RequestBody MedicionRequest solicitud) {
        return servicio.registrar(solicitud);
    }
}
