package cl.corpaliv.productos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.productos.exception.ProductoNoEncontradoException;
import cl.corpaliv.productos.model.Producto;
import cl.corpaliv.productos.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Pruebas unitarias de ProductoService.
// Se MOCKEA el repositorio (Mockito): no se usa la base de datos ni se levanta Spring.
// Así se prueba solo la lógica del service y las pruebas corren en milisegundos.
class ProductoServiceTest {

    private ProductoRepository repositorio;
    private ProductoService servicio;

    // Antes de cada prueba: un repositorio falso nuevo y el service real que lo usa.
    @BeforeEach
    void preparar() {
        repositorio = mock(ProductoRepository.class);
        servicio = new ProductoService(repositorio);
    }

    private Producto crearProducto(Long id, String nombre, Integer precio) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setDescripcion("Hecho en el taller de Alba Lab");
        producto.setPrecio(precio);
        producto.setCategoria("Producto");
        producto.setDisponible(true);
        return producto;
    }

    @Test
    void listarTodosDevuelveLoQueEntregaElRepositorio() {
        List<Producto> productos = List.of(crearProducto(1L, "Velas", 6990));
        when(repositorio.findAll()).thenReturn(productos);

        assertEquals(productos, servicio.listarTodos());
    }

    @Test
    void buscarPorIdDevuelveElProductoSiExiste() {
        Producto velas = crearProducto(1L, "Velas", 6990);
        when(repositorio.findById(1L)).thenReturn(Optional.of(velas));

        assertSame(velas, servicio.buscarPorId(1L));
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        ProductoNoEncontradoException error = assertThrows(
                ProductoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
        assertEquals("No existe un producto con id 99", error.getMessage());
    }

    @Test
    void crearIgnoraElIdQueVieneEnElCuerpo() {
        Producto nuevo = crearProducto(50L, "Jabones", 3990);
        // save devuelve el mismo objeto que recibe (como si la BD lo guardara).
        when(repositorio.save(any(Producto.class))).thenAnswer(llamada -> llamada.getArgument(0));

        Producto guardado = servicio.crear(nuevo);

        // El id lo asigna la base de datos, no quien hace la petición.
        assertNull(guardado.getId());
        verify(repositorio).save(nuevo);
    }

    @Test
    void actualizarCopiaLosDatosNuevosEnElProductoExistente() {
        Producto existente = crearProducto(1L, "Velas", 6990);
        Producto datosNuevos = crearProducto(null, "Velas aromáticas", null);
        datosNuevos.setCategoria("Servicio");
        datosNuevos.setDisponible(false);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(existente)).thenReturn(existente);

        Producto resultado = servicio.actualizar(1L, datosNuevos);

        assertEquals(1L, resultado.getId());
        assertEquals("Velas aromáticas", resultado.getNombre());
        assertNull(resultado.getPrecio());   // null = precio a convenir
        assertEquals("Servicio", resultado.getCategoria());
        assertEquals(false, resultado.getDisponible());
    }

    @Test
    void actualizarUnProductoInexistenteNoGuardaNada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductoNoEncontradoException.class,
                () -> servicio.actualizar(99L, crearProducto(null, "X", 1)));
        verify(repositorio, never()).save(any(Producto.class));
    }

    @Test
    void eliminarBorraElProductoExistente() {
        Producto velas = crearProducto(1L, "Velas", 6990);
        when(repositorio.findById(1L)).thenReturn(Optional.of(velas));

        servicio.eliminar(1L);

        verify(repositorio).delete(velas);
    }

    @Test
    void eliminarUnProductoInexistenteNoBorraNada() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductoNoEncontradoException.class, () -> servicio.eliminar(99L));
        verify(repositorio, never()).delete(any(Producto.class));
    }
}
