package cl.corpaliv.colaboraciones.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

// Pruebas unitarias de los permisos por rol.
// Se MOCKEA ClienteUsuarios: en vez de preguntarle de verdad a ms-usuarios por HTTP,
// el mock responde el usuario que cada prueba necesita (o lanza el error).
class VerificadorPermisosTest {

    private final UsuarioRemoto admin =
            new UsuarioRemoto(1L, "Andrea Morales", "admin@corpaliv.cl", "ADMINISTRADOR");
    private final UsuarioRemoto vinculacion =
            new UsuarioRemoto(2L, "Tomás Fuentes", "vinculacion@corpaliv.cl", "VINCULACION");
    private final UsuarioRemoto colaboradora =
            new UsuarioRemoto(3L, "Camila Rojas", "camila.rojas@ejemplo.cl", "COLABORADOR");

    private ClienteUsuarios clienteUsuarios;
    private VerificadorPermisos verificador;

    @BeforeEach
    void preparar() {
        clienteUsuarios = mock(ClienteUsuarios.class);
        when(clienteUsuarios.buscarUsuario(1L)).thenReturn(admin);
        when(clienteUsuarios.buscarUsuario(2L)).thenReturn(vinculacion);
        when(clienteUsuarios.buscarUsuario(3L)).thenReturn(colaboradora);
        verificador = new VerificadorPermisos(clienteUsuarios);
    }

    @Test
    void exigirSesionDevuelveElUsuarioDeMsUsuarios() {
        assertSame(colaboradora, verificador.exigirSesion(3L));
    }

    @Test
    void exigirSesionConUnIdQueNoEsCuentaLanza401() {
        when(clienteUsuarios.buscarUsuario(99L)).thenThrow(new SesionInvalidaException());

        assertThrows(SesionInvalidaException.class, () -> verificador.exigirSesion(99L));
    }

    @Test
    void siMsUsuariosNoRespondeSeLanza503() {
        when(clienteUsuarios.buscarUsuario(1L)).thenThrow(new ServicioUsuariosNoDisponibleException());

        assertThrows(ServicioUsuariosNoDisponibleException.class,
                () -> verificador.exigirAdministrador(1L));
    }

    @Test
    void exigirAdministradorSoloDejaPasarAlAdministrador() {
        assertSame(admin, verificador.exigirAdministrador(1L));

        AccesoDenegadoException error = assertThrows(
                AccesoDenegadoException.class, () -> verificador.exigirAdministrador(3L));
        assertEquals("Esta acción es solo para administradores", error.getMessage());
        assertThrows(AccesoDenegadoException.class, () -> verificador.exigirAdministrador(2L));
    }

    @Test
    void exigirEquipoDejaPasarAVinculacionYAdministrador() {
        assertSame(vinculacion, verificador.exigirEquipo(2L));
        assertSame(admin, verificador.exigirEquipo(1L));

        AccesoDenegadoException error = assertThrows(
                AccesoDenegadoException.class, () -> verificador.exigirEquipo(3L));
        assertEquals("Esta acción es solo para el equipo de CORPALIV", error.getMessage());
    }

    @Test
    void esPropietarioComparaElCorreoSinMayusculasNiEspacios() {
        assertTrue(verificador.esPropietario(colaboradora, " Camila.Rojas@Ejemplo.cl "));
        assertFalse(verificador.esPropietario(colaboradora, "otra.persona@ejemplo.cl"));
    }

    // Polimorfismo: el manejador solo conoce ExcepcionPermiso, y cada subclase
    // responde su propio código HTTP.
    @Test
    void cadaExcepcionDePermisoDefineSuCodigoHttp() {
        List<ExcepcionPermiso> errores = List.of(
                new AccesoDenegadoException("sin permiso"),
                new SesionInvalidaException(),
                new ServicioUsuariosNoDisponibleException());

        assertEquals(HttpStatus.FORBIDDEN, errores.get(0).getEstadoHttp());
        assertEquals(HttpStatus.UNAUTHORIZED, errores.get(1).getEstadoHttp());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, errores.get(2).getEstadoHttp());
    }
}
