package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// Cliente HTTP hacia ms-usuarios: comunicación entre microservicios.
// Este microservicio no tiene la tabla de usuarios (cada uno tiene su propia base),
// así que para saber el rol de alguien se lo pregunta a ms-usuarios.
@Component
public class ClienteUsuarios {

    private final RestClient restClient;

    // La URL viene de application.properties (corpaliv.usuarios.url): en el PC es
    // http://localhost:8084 y en Docker http://ms-usuarios:8084.
    public ClienteUsuarios(@Value("${corpaliv.usuarios.url}") String urlUsuarios) {
        this.restClient = RestClient.builder()
                .baseUrl(urlUsuarios)
                .build();
    }

    // GET {urlUsuarios}/api/usuarios/{id}
    public UsuarioRemoto buscarUsuario(Long id) {
        try {
            return restClient.get()
                    .uri("/api/usuarios/{id}", id)
                    .retrieve()
                    .body(UsuarioRemoto.class);
        } catch (HttpClientErrorException.NotFound e) {
            // ms-usuarios respondió 404: ese id no es una cuenta.
            throw new SesionInvalidaException();
        } catch (ResourceAccessException e) {
            // No hubo respuesta: ms-usuarios está apagado o la URL está mala.
            throw new ServicioUsuariosNoDisponibleException();
        }
    }
}
