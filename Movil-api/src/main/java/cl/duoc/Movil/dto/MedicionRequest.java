package cl.duoc.Movil.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MedicionRequest(
        @NotNull(message = "El punto de medición es obligatorio")
        Long puntoId,

        @NotNull(message = "El nivel de cloro es obligatorio")
        @DecimalMin(value = "0.0", message = "El nivel no puede ser negativo")
        @DecimalMax(value = "10.0", message = "El nivel no puede superar los 10 ppm")
        Double nivelCloro,

        @Size(max = 200, message = "La observación no puede superar los 200 caracteres")
        String observacion,

        String origen,

        String fechaHora
) {
}
