package cl.duoc.MovilDesviaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambioEstadoRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PENDIENTE|EN_GESTION|RESUELTA",
                message = "El estado debe ser PENDIENTE, EN_GESTION o RESUELTA")
        String estado,

        Long responsableId
) {
}
