package cl.corpaliv.usuarios.controller;

import cl.corpaliv.usuarios.dto.ActualizacionPerfil;
import cl.corpaliv.usuarios.dto.CambioContrasena;
import cl.corpaliv.usuarios.dto.CambioRol;
import cl.corpaliv.usuarios.dto.ConfirmacionRecuperacion;
import cl.corpaliv.usuarios.dto.InicioSesion;
import cl.corpaliv.usuarios.dto.Registro;
import cl.corpaliv.usuarios.dto.RespuestaRecuperacion;
import cl.corpaliv.usuarios.dto.SolicitudRecuperacion;
import cl.corpaliv.usuarios.model.Usuario;
import cl.corpaliv.usuarios.service.UsuarioService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Endpoints REST de usuarios. Recibe la petición, llama al servicio y devuelve JSON.
// Las acciones que dependen de quién las hace reciben el encabezado X-Usuario-Id,
// que la app envía con el id de la sesión iniciada.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST /api/usuarios/registro  → crea la cuenta como COLABORADOR
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@Valid @RequestBody Registro datos) {
        return usuarioService.registrar(datos);
    }

    // POST /api/usuarios/login  → devuelve el usuario (con su rol) si la contraseña es correcta
    @PostMapping("/login")
    public Usuario iniciarSesion(@Valid @RequestBody InicioSesion datos) {
        return usuarioService.iniciarSesion(datos);
    }

    // GET /api/usuarios/5
    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    // PUT /api/usuarios/5  → modifica el perfil propio
    @PutMapping("/{id}")
    public Usuario actualizarPerfil(@PathVariable Long id,
                                    @RequestHeader("X-Usuario-Id") Long idSolicitante,
                                    @Valid @RequestBody ActualizacionPerfil datos) {
        return usuarioService.actualizarPerfil(id, idSolicitante, datos);
    }

    // PUT /api/usuarios/5/contrasena  → cambia la contraseña propia
    @PutMapping("/{id}/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(@PathVariable Long id,
                                  @RequestHeader("X-Usuario-Id") Long idSolicitante,
                                  @Valid @RequestBody CambioContrasena datos) {
        usuarioService.cambiarContrasena(id, idSolicitante, datos);
    }

    // POST /api/usuarios/recuperacion  → genera un código de 6 números que vence en 10 minutos
    @PostMapping("/recuperacion")
    public RespuestaRecuperacion solicitarRecuperacion(@Valid @RequestBody SolicitudRecuperacion datos) {
        return usuarioService.solicitarRecuperacion(datos.correo());
    }

    // POST /api/usuarios/recuperacion/confirmar  → cambia la contraseña usando el código
    @PostMapping("/recuperacion/confirmar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarRecuperacion(@Valid @RequestBody ConfirmacionRecuperacion datos) {
        usuarioService.confirmarRecuperacion(datos);
    }

    // ---------- Solo ADMINISTRADOR ----------

    // GET /api/usuarios
    @GetMapping
    public List<Usuario> listar(@RequestHeader("X-Usuario-Id") Long idSolicitante) {
        return usuarioService.listarTodos(idSolicitante);
    }

    // PATCH /api/usuarios/5/rol  → { "rol": "VINCULACION" }
    @PatchMapping("/{id}/rol")
    public Usuario cambiarRol(@PathVariable Long id,
                              @RequestHeader("X-Usuario-Id") Long idSolicitante,
                              @Valid @RequestBody CambioRol cambio) {
        return usuarioService.cambiarRol(id, idSolicitante, cambio.rol());
    }

    // DELETE /api/usuarios/5
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id,
                         @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        usuarioService.eliminar(id, idSolicitante);
    }
}
