package cl.duoc.Movil.controller;

import cl.duoc.Movil.model.Granja;
import cl.duoc.Movil.repository.GranjaRepository;
import cl.duoc.Movil.repository.PuntoRepository;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/granjas")
public class GranjaController {

    private final GranjaRepository granjas;
    private final PuntoRepository puntos;

    public GranjaController(GranjaRepository granjas, PuntoRepository puntos) {
        this.granjas = granjas;
        this.puntos = puntos;
    }

    @GetMapping
    public List<Granja> listar() {
        return granjas.findAll();
    }

    @GetMapping("/{id}")
    public Granja obtener(@PathVariable Long id) {
        return granjas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La granja no existe"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Granja crear(@Valid @RequestBody Granja granja) {
        granja.setId(null);
        return granjas.save(granja);
    }

    @PutMapping("/{id}")
    public Granja actualizar(@PathVariable Long id, @Valid @RequestBody Granja datos) {
        Granja existente = obtener(id);
        existente.setNombre(datos.getNombre());
        existente.setUbicacion(datos.getUbicacion());
        return granjas.save(existente);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        Granja existente = obtener(id);
        if (puntos.existsByGranjaId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La granja tiene puntos de medición y no se puede eliminar");
        }
        granjas.delete(existente);
    }
}
