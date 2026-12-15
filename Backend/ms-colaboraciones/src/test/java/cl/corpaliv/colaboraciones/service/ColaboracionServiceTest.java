package cl.corpaliv.colaboraciones.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.colaboraciones.exception.ColaboracionNoEncontradaException;
import cl.corpaliv.colaboraciones.model.Colaboracion;
import cl.corpaliv.colaboraciones.repository.ColaboracionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Pruebas unitarias de ColaboracionService. Se MOCKEA el repositorio (sin base de datos).
class ColaboracionServiceTest {

    private ColaboracionRepository repositorio;
    private ColaboracionService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ColaboracionRepository.class);
        servicio = new ColaboracionService(repositorio);
    }

    // Solicitud de ejemplo con datos ficticios.
    private Colaboracion crearSolicitud(Long id, String estado) {
        Colaboracion solicitud = new Colaboracion();
        solicitud.setId(id);
        solicitud.setNombreContacto("Camila Rojas");
        solicitud.setOrganizacion("Empresa Ficticia SpA");
        solicitud.setCorreo("camila.rojas@ejemplo.cl");
        solicitud.setTipoColaboracion("Voluntariado");
        solicitud.setCantidadPersonas(5);
        solicitud.setFechaContacto(LocalDate.now().plusDays(7));
        solicitud.setAceptaContacto(true);
        solicitud.setEstado(estado);
        return solicitud;
    }

    @Test
    void listarTodasDevuelveLasMasNuevasPrimero() {
        List<Colaboracion> solicitudes = List.of(crearSolicitud(2L, "Pendiente"), crearSolicitud(1L, "Cerrada"));
        when(repositorio.findAllByOrderByIdDesc()).thenReturn(solicitudes);

        assertEquals(solicitudes, servicio.listarTodas());
    }

    @Test
    void listarPorCorreoQuitaLosEspaciosDelCorreo() {
        List<Colaboracion> deCamila = List.of(crearSolicitud(1L, "Pendiente"));
        when(repositorio.findByCorreoOrderByIdDesc("camila.rojas@ejemplo.cl")).thenReturn(deCamila);

        assertEquals(deCamila, servicio.listarPorCorreo("  camila.rojas@ejemplo.cl "));
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        ColaboracionNoEncontradaException error = assertThrows(
                ColaboracionNoEncontradaException.class, () -> servicio.buscarPorId(99L));
        assertEquals("No existe una colaboración con id 99", error.getMessage());
    }

    @Test
    void crearIgnoraIdYEstadoYPartePendiente() {
        // Alguien intenta crear una solicitud que ya viene "Cerrada" y con id.
        Colaboracion nueva = crearSolicitud(40L, "Cerrada");
        when(repositorio.save(any(Colaboracion.class))).thenAnswer(llamada -> llamada.getArgument(0));

        Colaboracion guardada = servicio.crear(nueva);

        assertNull(guardada.getId());
        assertEquals("Pendiente", guardada.getEstado());
    }

    @Test
    void actualizarCopiaLosDatosPeroNoCambiaElEstado() {
        Colaboracion existente = crearSolicitud(1L, "Contactado");
        Colaboracion datosNuevos = crearSolicitud(null, "Cerrada");
        datosNuevos.setTipoColaboracion("Donación");
        datosNuevos.setCantidadPersonas(12);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(existente)).thenReturn(existente);

        Colaboracion resultado = servicio.actualizar(1L, datosNuevos);

        assertEquals("Donación", resultado.getTipoColaboracion());
        assertEquals(12, resultado.getCantidadPersonas());
        // El estado solo se cambia con el PATCH del equipo de vinculación.
        assertEquals("Contactado", resultado.getEstado());
    }

    @Test
    void cambiarEstadoSoloCambiaElEstado() {
        Colaboracion existente = crearSolicitud(1L, "Pendiente");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(existente)).thenReturn(existente);

        Colaboracion resultado = servicio.cambiarEstado(1L, "Contactado");

        assertEquals("Contactado", resultado.getEstado());
        assertEquals("Voluntariado", resultado.getTipoColaboracion());
    }

    @Test
    void cambiarEstadoDeUnaSolicitudInexistenteNoGuarda() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ColaboracionNoEncontradaException.class, () -> servicio.cambiarEstado(99L, "Cerrada"));
        verify(repositorio, never()).save(any(Colaboracion.class));
    }

    @Test
    void eliminarBorraLaSolicitudExistente() {
        Colaboracion existente = crearSolicitud(1L, "Pendiente");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        servicio.eliminar(1L);

        verify(repositorio).delete(existente);
    }

    @Test
    void eliminarUnaSolicitudInexistenteNoBorraNada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ColaboracionNoEncontradaException.class, () -> servicio.eliminar(99L));
        verify(repositorio, never()).delete(any(Colaboracion.class));
    }

    @Test
    void buscarPorIdDevuelveLaSolicitudSiExiste() {
        Colaboracion existente = crearSolicitud(1L, "Pendiente");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        assertSame(existente, servicio.buscarPorId(1L));
    }
}
