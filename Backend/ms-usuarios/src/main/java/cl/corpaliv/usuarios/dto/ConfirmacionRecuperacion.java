package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// Cuerpo de POST /api/usuarios/recuperacion/confirmar: correo, código recibido y contraseña nueva.
public record ConfirmacionRecuperacion(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotNull(message = "El código es obligatorio")
        @Pattern(regexp = "^\\d{6}$", message = "El código tiene 6 números")
        String codigo,

        @NotNull(message = "La contraseña nueva es obligatoria")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,64}$",
                message = "La contraseña debe tener al menos 8 caracteres, con letras y números")
        String contrasenaNueva
) {
}
