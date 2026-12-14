package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// La persona que hace la petición no tiene el rol o el permiso necesario → 403.
public class AccesoDenegadoException extends ExcepcionNegocio {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.FORBIDDEN;
    }
}
