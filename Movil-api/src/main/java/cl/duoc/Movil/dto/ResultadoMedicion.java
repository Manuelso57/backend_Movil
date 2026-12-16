package cl.duoc.Movil.dto;

import cl.duoc.Movil.model.Alerta;
import cl.duoc.Movil.model.Medicion;

public record ResultadoMedicion(Medicion medicion, Alerta alerta) {
}
