package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.http.HttpStatus;

// La persona tiene sesión, pero su rol no le permite esta acción → 403.
public class AccesoDenegadoException extends ExcepcionPermiso {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.FORBIDDEN;
    }
}
