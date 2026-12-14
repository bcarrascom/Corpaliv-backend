package cl.corpaliv.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Cuerpo de PUT /api/usuarios/{id}: lo que la persona puede cambiar de su perfil.
// El correo no se cambia (identifica la cuenta) y el rol solo lo cambia un administrador.
public record ActualizacionPerfil(
        @NotNull(message = "El nombre es obligatorio")
        @Pattern(regexp = "^\\p{L}[\\p{L} ]{1,98}\\p{L}$",
                message = "El nombre debe tener al menos 3 letras, sin números ni símbolos")
        String nombre,

        @NotBlank(message = "La organización es obligatoria")
        @Size(max = 100, message = "La organización no puede superar los 100 caracteres")
        String organizacion
) {
}
