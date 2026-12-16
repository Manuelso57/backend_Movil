package cl.duoc.MovilDesviaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DesviacionRequest(
        @NotNull(message = "La alerta es obligatoria")
        Long alertaId,

        @NotNull(message = "El punto de medición es obligatorio")
        Long puntoId,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        String fechaDeteccion
) {
}
