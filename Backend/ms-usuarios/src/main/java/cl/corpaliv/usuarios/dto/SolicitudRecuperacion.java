package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

// Cuerpo de POST /api/usuarios/recuperacion: el correo de la cuenta que olvidó su contraseña.
public record SolicitudRecuperacion(
        @NotBlank(message = "El correo es obligatorio")
        String correo
) {
}
