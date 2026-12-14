package cl.corpaliv.usuarios.dto;

import cl.corpaliv.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;

// Cuerpo de PATCH /api/usuarios/{id}/rol: { "rol": "VINCULACION" }.
// Si el texto no es un valor del enum Rol, el JSON no se puede leer y responde 400.
public record CambioRol(
        @NotNull(message = "El rol es obligatorio")
        Rol rol
) {
}
