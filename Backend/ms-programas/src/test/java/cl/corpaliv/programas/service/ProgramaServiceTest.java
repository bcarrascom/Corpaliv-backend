package cl.corpaliv.programas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.programas.exception.ProgramaNoEncontradoException;
import cl.corpaliv.programas.model.Programa;
import cl.corpaliv.programas.repository.ProgramaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProgramaServiceTest {

    private ProgramaRepository repositorio;
    private ProgramaService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ProgramaRepository.class);
        servicio = new ProgramaService(repositorio);
    }

    @Test
    void listarTodosDevuelveLoQueEntregaElRepositorio() {
        List<Programa> programas = List.of(crearPrograma(1L, "Taller Sociolaboral"));
        when(repositorio.findAll()).thenReturn(programas);

        assertEquals(programas, servicio.listarTodos());
    }

    @Test
    void listarPublicadosConsultaSoloProgramasPublicadosYActivos() {
        List<Programa> programas = List.of(crearPrograma(1L, "Taller Sociolaboral"));
        when(repositorio.findByEstadoPublicacionAndActivoTrue("PUBLICADO")).thenReturn(programas);

        assertEquals(programas, servicio.listarPublicados());
        verify(repositorio).findByEstadoPublicacionAndActivoTrue("PUBLICADO");
    }

    @Test
    void buscarPorIdDevuelveElProgramaSiExiste() {
        Programa programa = crearPrograma(1L, "Taller Sociolaboral");
        when(repositorio.findById(1L)).thenReturn(Optional.of(programa));

        assertSame(programa, servicio.buscarPorId(1L));
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        ProgramaNoEncontradoException error = assertThrows(
                ProgramaNoEncontradoException.class, () -> servicio.buscarPorId(99L));
        assertEquals("No existe un programa con id 99", error.getMessage());
    }

    @Test
    void crearIgnoraElIdQueVieneEnElCuerpo() {
        Programa nuevo = crearPrograma(50L, "Taller Sociolaboral");
        Programa guardado = crearPrograma(1L, "Taller Sociolaboral");
        when(repositorio.save(nuevo)).thenAnswer(llamada -> {
            Programa recibido = llamada.getArgument(0);
            assertNull(recibido.getId());
            return guardado;
        });

        assertSame(guardado, servicio.crear(nuevo));
        verify(repositorio).save(nuevo);
    }

    @Test
    void actualizarCopiaLosDatosNuevosYConservaElIdExistente() {
        Programa existente = crearPrograma(1L, "Taller Sociolaboral");
        Programa datosNuevos = crearPrograma(50L, "Programa de Inclusión Laboral");
        datosNuevos.setResumen("Apoyo para la inclusión laboral");
        datosNuevos.setDescripcion("Acompañamiento para la incorporación al trabajo");
        datosNuevos.setCategoria("Inclusión laboral");
        datosNuevos.setImagenUrl("https://example.com/inclusion.jpg");
        datosNuevos.setEstadoPublicacion("BORRADOR");
        datosNuevos.setActivo(false);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(existente)).thenReturn(existente);

        Programa resultado = servicio.actualizar(1L, datosNuevos);

        assertSame(existente, resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(datosNuevos.getNombre(), resultado.getNombre());
        assertEquals(datosNuevos.getResumen(), resultado.getResumen());
        assertEquals(datosNuevos.getDescripcion(), resultado.getDescripcion());
        assertEquals(datosNuevos.getCategoria(), resultado.getCategoria());
        assertEquals(datosNuevos.getImagenUrl(), resultado.getImagenUrl());
        assertEquals(datosNuevos.getEstadoPublicacion(), resultado.getEstadoPublicacion());
        assertEquals(datosNuevos.getActivo(), resultado.getActivo());
        verify(repositorio).save(existente);
    }

    @Test
    void actualizarUnProgramaInexistenteNoGuardaNada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());
        Programa datosNuevos = crearPrograma(null, "Taller Sociolaboral");

        assertThrows(ProgramaNoEncontradoException.class,
                () -> servicio.actualizar(99L, datosNuevos));
        verify(repositorio, never()).save(any(Programa.class));
    }

    @Test
    void eliminarBorraElProgramaExistente() {
        Programa programa = crearPrograma(1L, "Taller Sociolaboral");
        when(repositorio.findById(1L)).thenReturn(Optional.of(programa));

        servicio.eliminar(1L);

        verify(repositorio).delete(programa);
    }

    @Test
    void eliminarUnProgramaInexistenteNoBorraNada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProgramaNoEncontradoException.class, () -> servicio.eliminar(99L));
        verify(repositorio, never()).delete(any(Programa.class));
    }

    private Programa crearPrograma(Long id, String nombre) {
        Programa programa = new Programa();
        programa.setId(id);
        programa.setNombre(nombre);
        programa.setResumen("Formación sociolaboral");
        programa.setDescripcion("Taller de habilidades sociales y laborales");
        programa.setCategoria("Taller");
        programa.setEstadoPublicacion("PUBLICADO");
        programa.setActivo(true);
        return programa;
    }
}
