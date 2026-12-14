package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// Un dato tiene buen formato pero no corresponde: la contraseña actual no coincide,
// o el código de recuperación es incorrecto o ya venció → 400.
public class DatoIncorrectoException extends ExcepcionNegocio {

    public DatoIncorrectoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.BAD_REQUEST;
    }
}
