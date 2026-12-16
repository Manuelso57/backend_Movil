package cl.duoc.MovilUsuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record VerificarRequest(
        @NotBlank(message = "El usuario es obligatorio")
        String usuario,

        @NotBlank(message = "El nombre completo es obligatorio")
        String nombre
) {
}
