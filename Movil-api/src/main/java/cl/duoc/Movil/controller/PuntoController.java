package cl.duoc.Movil.controller;

import cl.duoc.Movil.model.PuntoMedicion;
import cl.duoc.Movil.repository.GranjaRepository;
import cl.duoc.Movil.repository.MedicionRepository;
import cl.duoc.Movil.repository.PuntoRepository;
import cl.duoc.Movil.service.MonitoreoService;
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
@RequestMapping("/api/puntos")
public class PuntoController {

    private final PuntoRepository puntos;
    private final GranjaRepository granjas;
    private final MedicionRepository mediciones;

    public PuntoController(
            PuntoRepository puntos,
            GranjaRepository granjas,
            MedicionRepository mediciones) {
        this.puntos = puntos;
        this.granjas = granjas;
        this.mediciones = mediciones;
    }

    @GetMapping
    public List<PuntoMedicion> listar(@RequestParam(required = false) Long granjaId) {
        if (granjaId != null) {
            return puntos.findByGranjaId(granjaId);
        }
        return puntos.findAll();
    }

    @GetMapping("/{id}")
    public PuntoMedicion obtener(@PathVariable Long id) {
        return puntos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El punto de medición no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PuntoMedicion crear(@Valid @RequestBody PuntoMedicion punto) {
        validarGranja(punto.getGranjaId());
        punto.setId(null);
        punto.setEstadoActual("NORMAL");
        punto.setNivelActual(0.0);
        punto.setUltimaActualizacion(MonitoreoService.ahora());
        return puntos.save(punto);
    }

    @PutMapping("/{id}")
    public PuntoMedicion actualizar(@PathVariable Long id, @Valid @RequestBody PuntoMedicion datos) {
        PuntoMedicion existente = obtener(id);
        validarGranja(datos.getGranjaId());
        existente.setGranjaId(datos.getGranjaId());
        existente.setNombre(datos.getNombre());
        existente.setTipo(datos.getTipo());
        return puntos.save(existente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        PuntoMedicion existente = obtener(id);
        if (mediciones.existsByPuntoId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El punto tiene mediciones registradas y no se puede eliminar");
        }
        puntos.delete(existente);
    }

    private void validarGranja(Long granjaId) {
        if (!granjas.existsById(granjaId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La granja indicada no existe");
        }
    }
}
