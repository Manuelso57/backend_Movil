package cl.duoc.Movil.controller;

import cl.duoc.Movil.dto.RangosDto;
import cl.duoc.Movil.service.ClasificadorCloro;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rangos")
public class RangosController {

    private final ClasificadorCloro clasificador;

    public RangosController(ClasificadorCloro clasificador) {
        this.clasificador = clasificador;
    }

    @GetMapping
    public RangosDto obtener() {
        return clasificador.rangos();
    }
}
