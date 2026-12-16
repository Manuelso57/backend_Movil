package cl.duoc.MovilUsuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
        String nombre,

        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 3, max = 40, message = "El usuario debe tener entre 3 y 40 caracteres")
        String usuario,

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 4, max = 60, message = "La clave debe tener entre 4 y 60 caracteres")
        String clave,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "OPERARIO|EMPLEADO", message = "El rol debe ser OPERARIO o EMPLEADO")
        String rol
) {
}
