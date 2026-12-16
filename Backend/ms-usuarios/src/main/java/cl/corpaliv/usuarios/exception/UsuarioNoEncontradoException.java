package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// Se pide un usuario con un id que no existe → 404.
public class UsuarioNoEncontradoException extends ExcepcionNegocio {

    public UsuarioNoEncontradoException(Long id) {
        super("No existe un usuario con id " + id);
    }

    @Override
    public HttpStatus getEstadoHttp() {
        return HttpStatus.NOT_FOUND;
    }
}
