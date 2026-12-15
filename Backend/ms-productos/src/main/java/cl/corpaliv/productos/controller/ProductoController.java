package cl.corpaliv.productos.controller;

import cl.corpaliv.productos.model.Producto;
import cl.corpaliv.productos.seguridad.VerificadorPermisos;
import cl.corpaliv.productos.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Endpoints REST de productos. Recibe la petición, llama al servicio y devuelve JSON.
// Ver el catálogo es libre; crear, editar y eliminar es solo para administradores.
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final VerificadorPermisos verificadorPermisos;

    public ProductoController(ProductoService productoService, VerificadorPermisos verificadorPermisos) {
        this.productoService = productoService;
        this.verificadorPermisos = verificadorPermisos;
    }

    // GET /api/productos
    @GetMapping
    public List<Producto> listar() {
        return productoService.listarTodos();
    }

    // GET /api/productos/5
    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    // ---------- Solo ADMINISTRADOR (encabezado X-Usuario-Id) ----------

    // POST /api/productos  (el producto viene en el cuerpo como JSON)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@RequestHeader("X-Usuario-Id") Long idSolicitante,
                          @Valid @RequestBody Producto producto) {
        verificadorPermisos.exigirAdministrador(idSolicitante);
        return productoService.crear(producto);
    }

    // PUT /api/productos/5
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id,
                               @RequestHeader("X-Usuario-Id") Long idSolicitante,
                               @Valid @RequestBody Producto producto) {
        verificadorPermisos.exigirAdministrador(idSolicitante);
        return productoService.actualizar(id, producto);
    }

    // DELETE /api/productos/5
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,
                         @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        verificadorPermisos.exigirAdministrador(idSolicitante);
        productoService.eliminar(id);
    }
}
