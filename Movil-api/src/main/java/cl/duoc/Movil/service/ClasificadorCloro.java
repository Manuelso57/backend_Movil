package cl.duoc.Movil.service;

import cl.duoc.Movil.dto.RangosDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ClasificadorCloro {

    private final double criticoMin;
    private final double advertenciaMin;
    private final double normalMin;
    private final double normalMax;
    private final double advertenciaMax;

    public ClasificadorCloro(
            @Value("${cloro.rango.critico-min}") double criticoMin,
            @Value("${cloro.rango.advertencia-min}") double advertenciaMin,
            @Value("${cloro.rango.normal-min}") double normalMin,
            @Value("${cloro.rango.normal-max}") double normalMax,
            @Value("${cloro.rango.advertencia-max}") double advertenciaMax) {
        this.criticoMin = criticoMin;
        this.advertenciaMin = advertenciaMin;
        this.normalMin = normalMin;
        this.normalMax = normalMax;
        this.advertenciaMax = advertenciaMax;
    }

    public String clasificar(double nivel) {
        if (nivel >= normalMin && nivel <= normalMax) {
            return "NORMAL";
        }
        boolean advertenciaBaja = nivel >= criticoMin && nivel <= normalMin;
        boolean advertenciaAlta = nivel >= normalMax && nivel <= advertenciaMax;
        if (advertenciaBaja || advertenciaAlta) {
            return "ADVERTENCIA";
        }
        return "CRITICO";
    }

    public String mensaje(double nivel, String estado) {
        String valor = String.valueOf(nivel);
        if ("CRITICO".equals(estado)) {
            return "Nivel crítico de cloro libre (" + valor + " ppm)";
        }
        if (nivel < normalMin) {
            return "Cloro libre bajo el rango normal (" + valor + " ppm)";
        }
        return "Cloro libre sobre el rango normal (" + valor + " ppm)";
    }

    public RangosDto rangos() {
        return new RangosDto(criticoMin, advertenciaMin, normalMin, normalMax, advertenciaMax, "ppm");
    }
}
