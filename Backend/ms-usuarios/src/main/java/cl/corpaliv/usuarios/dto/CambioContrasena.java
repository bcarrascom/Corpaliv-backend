package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// Cuerpo de PUT /api/usuarios/{id}/contrasena: hay que saber la actual para poner una nueva.
public record CambioContrasena(
        @NotBlank(message = "Ingresa tu contraseña actual")
        String contrasenaActual,

        @NotNull(message = "La contraseña nueva es obligatoria")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,64}$",
                message = "La contraseña debe tener al menos 8 caracteres, con letras y números")
        String contrasenaNueva
) {
}
