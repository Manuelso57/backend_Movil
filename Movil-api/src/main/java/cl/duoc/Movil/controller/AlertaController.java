package cl.duoc.Movil.controller;

import cl.duoc.Movil.model.Alerta;
import cl.duoc.Movil.repository.AlertaRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaRepository alertas;

    public AlertaController(AlertaRepository alertas) {
        this.alertas = alertas;
    }

    @GetMapping
    public List<Alerta> listar(@RequestParam(required = false) Boolean activa) {
        if (activa != null) {
            return alertas.findByActiva(activa);
        }
        return alertas.findAll();
    }

    @PutMapping("/{id}/cerrar")
    public Alerta cerrar(@PathVariable Long id) {
        Alerta alerta = alertas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La alerta no existe"));
        alerta.setActiva(false);
        return alertas.save(alerta);
    }

    @PutMapping("/punto/{puntoId}/cerrar")
    @Transactional
    public Map<String, Integer> cerrarPorPunto(@PathVariable Long puntoId) {
        List<Alerta> activas = alertas.findByPuntoIdAndActivaTrue(puntoId);
        for (Alerta alerta : activas) {
            alerta.setActiva(false);
        }
        alertas.saveAll(activas);
        return Map.of("cerradas", activas.size());
    }
}
