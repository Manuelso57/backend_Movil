package cl.duoc.MovilUsuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
        String nombre,

        @Size(min = 4, max = 60, message = "La clave debe tener entre 4 y 60 caracteres")
        String clave
) {
}
