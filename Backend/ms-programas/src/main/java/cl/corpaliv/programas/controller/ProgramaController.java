package cl.corpaliv.programas.controller;

import cl.corpaliv.programas.model.Programa;
import cl.corpaliv.programas.seguridad.VerificadorPermisos;
import cl.corpaliv.programas.service.ProgramaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programas")
@CrossOrigin(origins = "*")
public class ProgramaController {

    private final ProgramaService programaService;
    // Revisa con ms-usuarios que quien crea, edita o elimina sea ADMINISTRADOR.
    private final VerificadorPermisos verificadorPermisos;

    public ProgramaController(ProgramaService programaService, VerificadorPermisos verificadorPermisos) {
        this.programaService = programaService;
        this.verificadorPermisos = verificadorPermisos;
    }

    // Obtener todos los programas
    @GetMapping
    public ResponseEntity<List<Programa>> listarTodos() {
        return ResponseEntity.ok(programaService.listarTodos());
    }

    // Obtener solamente los programas publicados y activos
    @GetMapping("/publicados")
    public ResponseEntity<List<Programa>> listarPublicados() {
        return ResponseEntity.ok(programaService.listarPublicados());
    }

    // Buscar un programa por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Programa> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(programaService.buscarPorId(id));
    }

    // Crear un programa (solo ADMINISTRADOR)
    @PostMapping
    public ResponseEntity<Programa> crear(
            @RequestHeader("X-Usuario-Id") Long idSolicitante,
            @Valid @RequestBody Programa programa) {
        verificadorPermisos.exigirAdministrador(idSolicitante);
        Programa nuevoPrograma = programaService.crear(programa);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPrograma);
    }

    // Actualizar un programa (solo ADMINISTRADOR)
    @PutMapping("/{id}")
    public ResponseEntity<Programa> actualizar(
            @PathVariable Long id,
            @RequestHeader("X-Usuario-Id") Long idSolicitante,
            @Valid @RequestBody Programa programa) {

        verificadorPermisos.exigirAdministrador(idSolicitante);
        return ResponseEntity.ok(programaService.actualizar(id, programa));
    }

    // Eliminar un programa (solo ADMINISTRADOR)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        verificadorPermisos.exigirAdministrador(idSolicitante);
        programaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
