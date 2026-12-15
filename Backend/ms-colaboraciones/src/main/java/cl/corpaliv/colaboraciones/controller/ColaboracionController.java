package cl.corpaliv.colaboraciones.controller;

import cl.corpaliv.colaboraciones.dto.CambioEstado;
import cl.corpaliv.colaboraciones.model.Colaboracion;
import cl.corpaliv.colaboraciones.seguridad.AccesoDenegadoException;
import cl.corpaliv.colaboraciones.seguridad.UsuarioRemoto;
import cl.corpaliv.colaboraciones.seguridad.VerificadorPermisos;
import cl.corpaliv.colaboraciones.service.ColaboracionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Endpoints REST de las solicitudes de colaboración. Todos piden sesión (X-Usuario-Id):
// - Colaborador: envía solicitudes y ve, edita o elimina SOLO las suyas (las de su correo).
// - Vinculación y Administrador (el equipo): ven todas y cambian su estado.
// - Solo el Administrador puede eliminar solicitudes de otras personas.
@RestController
@RequestMapping("/api/colaboraciones")
public class ColaboracionController {

    private final ColaboracionService colaboracionService;
    private final VerificadorPermisos verificadorPermisos;

    public ColaboracionController(ColaboracionService colaboracionService,
                                  VerificadorPermisos verificadorPermisos) {
        this.colaboracionService = colaboracionService;
        this.verificadorPermisos = verificadorPermisos;
    }

    // GET /api/colaboraciones                     -> todas (solo el equipo)
    // GET /api/colaboraciones?correo=ana@mail.cl  -> solo las de ese correo (la dueña o el equipo)
    @GetMapping
    public List<Colaboracion> listar(@RequestHeader("X-Usuario-Id") Long idSolicitante,
                                     @RequestParam(required = false) String correo) {
        if (correo == null || correo.isBlank()) {
            verificadorPermisos.exigirEquipo(idSolicitante);
            return colaboracionService.listarTodas();
        }
        UsuarioRemoto usuario = verificadorPermisos.exigirSesion(idSolicitante);
        exigirPropietarioOEquipo(usuario, correo);
        return colaboracionService.listarPorCorreo(correo);
    }

    // GET /api/colaboraciones/5
    @GetMapping("/{id}")
    public Colaboracion buscarPorId(@PathVariable Long id,
                                    @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        UsuarioRemoto usuario = verificadorPermisos.exigirSesion(idSolicitante);
        Colaboracion colaboracion = colaboracionService.buscarPorId(id);
        exigirPropietarioOEquipo(usuario, colaboracion.getCorreo());
        return colaboracion;
    }

    // POST /api/colaboraciones
    // La solicitud queda a nombre del correo de la cuenta, aunque el JSON traiga otro.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Colaboracion crear(@RequestHeader("X-Usuario-Id") Long idSolicitante,
                              @Valid @RequestBody Colaboracion colaboracion) {
        UsuarioRemoto usuario = verificadorPermisos.exigirSesion(idSolicitante);
        colaboracion.setCorreo(usuario.correo());
        return colaboracionService.crear(colaboracion);
    }

    // PUT /api/colaboraciones/5  (edita los datos, no el estado). Solo la dueña o el dueño.
    @PutMapping("/{id}")
    public Colaboracion actualizar(@PathVariable Long id,
                                   @RequestHeader("X-Usuario-Id") Long idSolicitante,
                                   @Valid @RequestBody Colaboracion colaboracion) {
        UsuarioRemoto usuario = verificadorPermisos.exigirSesion(idSolicitante);
        Colaboracion existente = colaboracionService.buscarPorId(id);
        if (!verificadorPermisos.esPropietario(usuario, existente.getCorreo())) {
            throw new AccesoDenegadoException("Solo puedes editar tus propias solicitudes");
        }
        colaboracion.setCorreo(usuario.correo());
        return colaboracionService.actualizar(id, colaboracion);
    }

    // PATCH /api/colaboraciones/5/estado  con { "estado": "Contactado" }. Solo el equipo.
    @PatchMapping("/{id}/estado")
    public Colaboracion cambiarEstado(@PathVariable Long id,
                                      @RequestHeader("X-Usuario-Id") Long idSolicitante,
                                      @Valid @RequestBody CambioEstado cambio) {
        verificadorPermisos.exigirEquipo(idSolicitante);
        return colaboracionService.cambiarEstado(id, cambio.estado());
    }

    // DELETE /api/colaboraciones/5. La dueña o el dueño, o un Administrador.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,
                         @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        UsuarioRemoto usuario = verificadorPermisos.exigirSesion(idSolicitante);
        Colaboracion existente = colaboracionService.buscarPorId(id);
        boolean esPropietario = verificadorPermisos.esPropietario(usuario, existente.getCorreo());
        if (!esPropietario && !verificadorPermisos.esAdministrador(usuario)) {
            throw new AccesoDenegadoException("Solo puedes eliminar tus propias solicitudes");
        }
        colaboracionService.eliminar(id);
    }

    // Ver solicitudes de un correo: la persona dueña de ese correo o alguien del equipo.
    private void exigirPropietarioOEquipo(UsuarioRemoto usuario, String correo) {
        boolean esPropietario = verificadorPermisos.esPropietario(usuario, correo);
        if (!esPropietario && !verificadorPermisos.esEquipo(usuario)) {
            throw new AccesoDenegadoException("Solo puedes ver tus propias solicitudes");
        }
    }
}
