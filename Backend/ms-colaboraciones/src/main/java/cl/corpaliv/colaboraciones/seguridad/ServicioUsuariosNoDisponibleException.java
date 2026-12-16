package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.http.HttpStatus;

// ms-usuarios no responde (apagado o sin red), así que no se puede revisar el rol → 503.
public class ServicioUsuariosNoDisponibleException extends ExcepcionPermiso {

    public ServicioUsuariosNoDisponibleException() {
        super("No se pudo verificar tu cuenta: el servicio de usuarios no responde");
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.SERVICE_UNAVAILABLE;
    }
}
