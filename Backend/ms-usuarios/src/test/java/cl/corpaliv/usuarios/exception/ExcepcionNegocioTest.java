package cl.corpaliv.usuarios.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

// Polimorfismo: ManejadorErrores trata todas como ExcepcionNegocio,
// y cada subclase responde su propio código HTTP y su mensaje.
class ExcepcionNegocioTest {

    @Test
    void cadaExcepcionDeNegocioDefineSuCodigoHttp() {
        List<ExcepcionNegocio> errores = List.of(
                new UsuarioNoEncontradoException(9L),
                new CorreoYaRegistradoException("ana@ejemplo.cl"),
                new CredencialesInvalidasException(),
                new AccesoDenegadoException("sin permiso"),
                new DatoIncorrectoException("dato malo"));

        assertEquals(HttpStatus.NOT_FOUND, errores.get(0).getEstadoHttp());
        assertEquals(HttpStatus.CONFLICT, errores.get(1).getEstadoHttp());
        assertEquals(HttpStatus.UNAUTHORIZED, errores.get(2).getEstadoHttp());
        assertEquals(HttpStatus.FORBIDDEN, errores.get(3).getEstadoHttp());
        assertEquals(HttpStatus.BAD_REQUEST, errores.get(4).getEstadoHttp());
    }

    @Test
    void losMensajesSeArmanConLosDatosRecibidos() {
        assertEquals("No existe un usuario con id 9", new UsuarioNoEncontradoException(9L).getMessage());
        assertEquals("Ya existe una cuenta con el correo ana@ejemplo.cl",
                new CorreoYaRegistradoException("ana@ejemplo.cl").getMessage());
        assertEquals("Correo o contraseña incorrectos", new CredencialesInvalidasException().getMessage());
    }
}
