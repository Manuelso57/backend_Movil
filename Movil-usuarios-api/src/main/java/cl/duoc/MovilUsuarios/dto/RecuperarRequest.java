package cl.duoc.MovilUsuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecuperarRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String usuario,

        @NotBlank(message = "El nombre completo es obligatorio")
        String nombre,

        @NotBlank(message = "La nueva clave es obligatoria")
        @Size(min = 4, max = 60, message = "La clave debe tener entre 4 y 60 caracteres")
        String nuevaClave
) {
}
