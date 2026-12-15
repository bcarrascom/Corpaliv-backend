package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.http.HttpStatus;

// El id del encabezado X-Usuario-Id no corresponde a ninguna cuenta en ms-usuarios → 401.
public class SesionInvalidaException extends ExcepcionPermiso {

    public SesionInvalidaException() {
        super("Tu sesión no es válida. Vuelve a iniciar sesión");
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.UNAUTHORIZED;
    }
}
