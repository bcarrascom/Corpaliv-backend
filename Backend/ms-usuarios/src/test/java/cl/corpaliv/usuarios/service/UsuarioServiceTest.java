package cl.corpaliv.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.usuarios.dto.ActualizacionPerfil;
import cl.corpaliv.usuarios.dto.CambioContrasena;
import cl.corpaliv.usuarios.dto.ConfirmacionRecuperacion;
import cl.corpaliv.usuarios.dto.InicioSesion;
import cl.corpaliv.usuarios.dto.Registro;
import cl.corpaliv.usuarios.dto.RespuestaRecuperacion;
import cl.corpaliv.usuarios.exception.AccesoDenegadoException;
import cl.corpaliv.usuarios.exception.CorreoYaRegistradoException;
import cl.corpaliv.usuarios.exception.CredencialesInvalidasException;
import cl.corpaliv.usuarios.exception.DatoIncorrectoException;
import cl.corpaliv.usuarios.exception.UsuarioNoEncontradoException;
import cl.corpaliv.usuarios.model.Rol;
import cl.corpaliv.usuarios.model.Usuario;
import cl.corpaliv.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

// Pruebas unitarias de UsuarioService.
// Se MOCKEAN el repositorio (sin base de datos) y el cifrador de contraseñas:
// así la prueba decide qué "cifra" y si una contraseña "coincide", sin depender de BCrypt.
class UsuarioServiceTest {

    private UsuarioRepository repositorio;
    private PasswordEncoder cifrador;
    private UsuarioService servicio;

    private Usuario admin;
    private Usuario camila;

    @BeforeEach
    void preparar() {
        repositorio = mock(UsuarioRepository.class);
        cifrador = mock(PasswordEncoder.class);
        servicio = new UsuarioService(repositorio, cifrador);

        admin = crearUsuario(1L, "admin@corpaliv.cl", Rol.ADMINISTRADOR);
        camila = crearUsuario(3L, "camila.rojas@ejemplo.cl", Rol.COLABORADOR);
        when(repositorio.findById(1L)).thenReturn(Optional.of(admin));
        when(repositorio.findById(3L)).thenReturn(Optional.of(camila));
        when(repositorio.findByCorreo("camila.rojas@ejemplo.cl")).thenReturn(Optional.of(camila));
        // save devuelve el mismo usuario que recibe (como si la BD lo guardara).
        when(repositorio.save(any(Usuario.class))).thenAnswer(llamada -> llamada.getArgument(0));
    }

    private Usuario crearUsuario(Long id, String correo, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre("Persona de prueba");
        usuario.setCorreo(correo);
        usuario.setOrganizacion("Organización Ficticia");
        usuario.setRol(rol);
        usuario.setContrasenaCifrada("cifrada-vieja");
        return usuario;
    }

    // ---------- Registro e inicio de sesión ----------

    @Test
    void registrarCreaUnColaboradorConCorreoNormalizadoYContrasenaCifrada() {
        when(cifrador.encode("Clave2026")).thenReturn("cifrada-nueva");
        Registro datos = new Registro(" Pedro Soto ", " Pedro.Soto@Ejemplo.cl ", " Taller Sur ", "Clave2026");

        Usuario nuevo = servicio.registrar(datos);

        assertEquals("Pedro Soto", nuevo.getNombre());
        assertEquals("pedro.soto@ejemplo.cl", nuevo.getCorreo());
        assertEquals("Taller Sur", nuevo.getOrganizacion());
        assertEquals(Rol.COLABORADOR, nuevo.getRol());
        // Nunca se guarda la contraseña tal como se escribió.
        assertEquals("cifrada-nueva", nuevo.getContrasenaCifrada());
    }

    @Test
    void registrarUnCorreoRepetidoLanza409YNoGuarda() {
        when(repositorio.existsByCorreo("camila.rojas@ejemplo.cl")).thenReturn(true);
        Registro datos = new Registro("Camila", "camila.rojas@ejemplo.cl", "X", "Clave2026");

        assertThrows(CorreoYaRegistradoException.class, () -> servicio.registrar(datos));
        verify(repositorio, never()).save(any(Usuario.class));
    }

    @Test
    void iniciarSesionConDatosCorrectosDevuelveElUsuario() {
        when(cifrador.matches("Corpaliv2026", "cifrada-vieja")).thenReturn(true);

        Usuario resultado = servicio.iniciarSesion(new InicioSesion("Camila.Rojas@ejemplo.cl", "Corpaliv2026"));

        assertSame(camila, resultado);
    }

    @Test
    void iniciarSesionConContrasenaMalaOCorreoInexistenteLanza401() {
        when(cifrador.matches("otra", "cifrada-vieja")).thenReturn(false);
        when(repositorio.findByCorreo("nadie@ejemplo.cl")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(new InicioSesion("camila.rojas@ejemplo.cl", "otra")));
        // Mismo error en ambos casos: así no se revela qué correos tienen cuenta.
        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.iniciarSesion(new InicioSesion("nadie@ejemplo.cl", "Clave2026")));
    }

    @Test
    void buscarPorIdInexistenteLanza404() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    // ---------- Perfil y contraseña (solo la propia cuenta) ----------

    @Test
    void actualizarPerfilPropioCambiaNombreYOrganizacion() {
        Usuario resultado = servicio.actualizarPerfil(3L, 3L, new ActualizacionPerfil(" Camila R. ", " Nueva Org "));

        assertEquals("Camila R.", resultado.getNombre());
        assertEquals("Nueva Org", resultado.getOrganizacion());
    }

    @Test
    void actualizarElPerfilDeOtraPersonaLanza403() {
        ActualizacionPerfil datos = new ActualizacionPerfil("Intruso", "X");

        assertThrows(AccesoDenegadoException.class, () -> servicio.actualizarPerfil(3L, 1L, datos));
        verify(repositorio, never()).save(any(Usuario.class));
    }

    @Test
    void cambiarContrasenaConLaActualCorrectaGuardaLaNueva() {
        when(cifrador.matches("Corpaliv2026", "cifrada-vieja")).thenReturn(true);
        when(cifrador.encode("NuevaClave1")).thenReturn("cifrada-nueva");

        servicio.cambiarContrasena(3L, 3L, new CambioContrasena("Corpaliv2026", "NuevaClave1"));

        assertEquals("cifrada-nueva", camila.getContrasenaCifrada());
    }

    @Test
    void cambiarContrasenaConLaActualIncorrectaLanza400() {
        when(cifrador.matches("mala", "cifrada-vieja")).thenReturn(false);

        DatoIncorrectoException error = assertThrows(DatoIncorrectoException.class,
                () -> servicio.cambiarContrasena(3L, 3L, new CambioContrasena("mala", "NuevaClave1")));
        assertEquals("La contraseña actual no es correcta", error.getMessage());
        assertEquals("cifrada-vieja", camila.getContrasenaCifrada());
    }

    @Test
    void cambiarLaContrasenaDeOtraPersonaLanza403() {
        assertThrows(AccesoDenegadoException.class,
                () -> servicio.cambiarContrasena(3L, 1L, new CambioContrasena("x", "NuevaClave1")));
    }

    // ---------- Recuperación de contraseña ----------

    @Test
    void solicitarRecuperacionGuardaUnCodigoDeSeisDigitosQueVenceEnDiezMinutos() {
        RespuestaRecuperacion respuesta = servicio.solicitarRecuperacion(" camila.rojas@ejemplo.cl ");

        assertTrue(respuesta.codigo().matches("\\d{6}"));
        assertEquals(respuesta.codigo(), camila.getCodigoRecuperacion());
        assertEquals(10, respuesta.minutosVigencia());
        assertTrue(camila.getCodigoVence().isAfter(LocalDateTime.now().plusMinutes(9)));
    }

    @Test
    void solicitarRecuperacionDeUnCorreoSinCuentaLanza400() {
        when(repositorio.findByCorreo("nadie@ejemplo.cl")).thenReturn(Optional.empty());

        assertThrows(DatoIncorrectoException.class, () -> servicio.solicitarRecuperacion("nadie@ejemplo.cl"));
    }

    @Test
    void confirmarRecuperacionConCodigoVigenteCambiaLaContrasenaYBorraElCodigo() {
        camila.setCodigoRecuperacion("123456");
        camila.setCodigoVence(LocalDateTime.now().plusMinutes(5));
        when(cifrador.encode("NuevaClave1")).thenReturn("cifrada-nueva");

        servicio.confirmarRecuperacion(new ConfirmacionRecuperacion("camila.rojas@ejemplo.cl", "123456", "NuevaClave1"));

        assertEquals("cifrada-nueva", camila.getContrasenaCifrada());
        // El código no sirve una segunda vez.
        assertNull(camila.getCodigoRecuperacion());
        assertNull(camila.getCodigoVence());
    }

    @Test
    void confirmarRecuperacionConCodigoMaloVencidoOSinCodigoLanza400() {
        ConfirmacionRecuperacion datos =
                new ConfirmacionRecuperacion("camila.rojas@ejemplo.cl", "123456", "NuevaClave1");

        // Sin código pedido
        assertThrows(DatoIncorrectoException.class, () -> servicio.confirmarRecuperacion(datos));

        // Código distinto
        camila.setCodigoRecuperacion("654321");
        camila.setCodigoVence(LocalDateTime.now().plusMinutes(5));
        assertThrows(DatoIncorrectoException.class, () -> servicio.confirmarRecuperacion(datos));

        // Código correcto pero vencido
        camila.setCodigoRecuperacion("123456");
        camila.setCodigoVence(LocalDateTime.now().minusMinutes(1));
        DatoIncorrectoException error =
                assertThrows(DatoIncorrectoException.class, () -> servicio.confirmarRecuperacion(datos));
        assertEquals("El código es incorrecto o ya venció", error.getMessage());
        assertEquals("cifrada-vieja", camila.getContrasenaCifrada());
    }

    // ---------- Administración (solo ADMINISTRADOR) ----------

    @Test
    void elAdministradorPuedeListarLasCuentas() {
        when(repositorio.findAll()).thenReturn(List.of(admin, camila));

        assertEquals(List.of(admin, camila), servicio.listarTodos(1L));
    }

    @Test
    void unColaboradorNoPuedeListarLasCuentas() {
        AccesoDenegadoException error =
                assertThrows(AccesoDenegadoException.class, () -> servicio.listarTodos(3L));
        assertEquals("Esta acción es solo para administradores", error.getMessage());
    }

    @Test
    void elAdministradorCambiaElRolDeOtraCuenta() {
        Usuario resultado = servicio.cambiarRol(3L, 1L, Rol.VINCULACION);

        assertEquals(Rol.VINCULACION, resultado.getRol());
    }

    @Test
    void noSePuedeCambiarElRolPropioNiAsignarVisitante() {
        DatoIncorrectoException propio =
                assertThrows(DatoIncorrectoException.class, () -> servicio.cambiarRol(1L, 1L, Rol.COLABORADOR));
        assertEquals("No puedes cambiar tu propio rol", propio.getMessage());

        assertThrows(DatoIncorrectoException.class, () -> servicio.cambiarRol(3L, 1L, Rol.VISITANTE));
        assertEquals(Rol.COLABORADOR, camila.getRol());
    }

    @Test
    void elAdministradorEliminaOtraCuentaPeroNoLaSuya() {
        servicio.eliminar(3L, 1L);
        verify(repositorio).delete(camila);

        assertThrows(DatoIncorrectoException.class, () -> servicio.eliminar(1L, 1L));
        verify(repositorio, never()).delete(admin);
    }

    @Test
    void unColaboradorNoPuedeEliminarCuentas() {
        assertThrows(AccesoDenegadoException.class, () -> servicio.eliminar(1L, 3L));
        verify(repositorio, never()).delete(any(Usuario.class));
    }
}
