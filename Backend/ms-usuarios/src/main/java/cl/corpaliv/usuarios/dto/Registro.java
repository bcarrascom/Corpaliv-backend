package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Cuerpo de POST /api/usuarios/registro. Trae la contraseña en texto: el servicio la
// cifra antes de guardarla. Las reglas son las mismas que valida la app.
public record Registro(
        @NotNull(message = "El nombre es obligatorio")
        @Pattern(regexp = "^\\p{L}[\\p{L} ]{1,98}\\p{L}$",
                message = "El nombre debe tener al menos 3 letras, sin números ni símbolos")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Ingresa un correo válido, por ejemplo nombre@correo.cl")
        String correo,

        @NotBlank(message = "La organización es obligatoria")
        @Size(max = 100, message = "La organización no puede superar los 100 caracteres")
        String organizacion,

        // Al menos 8 caracteres, con al menos una letra y un número.
        @NotNull(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,64}$",
                message = "La contraseña debe tener al menos 8 caracteres, con letras y números")
        String contrasena
) {
}
