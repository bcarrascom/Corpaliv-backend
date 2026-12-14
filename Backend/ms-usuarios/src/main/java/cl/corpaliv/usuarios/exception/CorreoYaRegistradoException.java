package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// Alguien intenta registrarse con un correo que ya tiene cuenta → 409 (conflicto).
public class CorreoYaRegistradoException extends ExcepcionNegocio {

    public CorreoYaRegistradoException(String correo) {
        super("Ya existe una cuenta con el correo " + correo);
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.CONFLICT;
    }
}
