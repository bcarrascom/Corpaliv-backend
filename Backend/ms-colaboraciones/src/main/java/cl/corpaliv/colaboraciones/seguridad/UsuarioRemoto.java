package cl.corpaliv.colaboraciones.seguridad;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Datos de un usuario tal como los devuelve ms-usuarios (GET /api/usuarios/{id}).
// No es una tabla de este microservicio: solo transporta la respuesta.
// ignoreUnknown: si ms-usuarios agrega campos nuevos, aquí no se rompe nada.
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioRemoto(Long id, String nombre, String correo, String rol) {
}
