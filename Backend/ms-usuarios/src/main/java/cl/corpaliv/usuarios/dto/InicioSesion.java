package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

// Cuerpo de POST /api/usuarios/login.
// Aquí solo se revisa que vengan; si son correctos lo decide el servicio.
public record InicioSesion(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        String contrasena
) {
}
