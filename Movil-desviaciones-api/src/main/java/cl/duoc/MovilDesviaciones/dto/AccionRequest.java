package cl.duoc.MovilDesviaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccionRequest(
        @NotNull(message = "La desviación es obligatoria")
        Long desviacionId,

        @NotNull(message = "El usuario es obligatorio")
        Long usuarioId,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(min = 5, max = 200, message = "La descripción debe tener entre 5 y 200 caracteres")
        String descripcion,

        String fechaHora,

        @Size(max = 300, message = "La ruta de la foto es demasiado larga")
        String fotoRuta
) {
}
