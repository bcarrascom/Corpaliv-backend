package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// Correo o contraseña incorrectos al iniciar sesión → 401.
// El mensaje no dice cuál de los dos falló, para no revelar qué correos tienen cuenta.
public class CredencialesInvalidasException extends ExcepcionNegocio {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.UNAUTHORIZED;
    }
}
