package cl.corpaliv.usuarios.service;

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
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Lógica de negocio de los usuarios: registro, inicio de sesión, perfil, contraseña y roles.
// El controller llama a esta clase, y esta clase es la única que usa el repositorio.
@Service
public class UsuarioService {

    public static final int MINUTOS_VIGENCIA_CODIGO = 10;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder cifrador;
    private final SecureRandom aleatorio = new SecureRandom();

    // Spring entrega el repositorio y el cifrador por el constructor (inyección de dependencias).
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder cifrador) {
        this.usuarioRepository = usuarioRepository;
        this.cifrador = cifrador;
    }

    // ---------- Cuenta ----------

    public Usuario registrar(Registro datos) {
        String correo = normalizarCorreo(datos.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoYaRegistradoException(correo);
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(datos.nombre().trim());
        nuevo.setCorreo(correo);
        nuevo.setOrganizacion(datos.organizacion().trim());
        // Toda persona que se registra parte como colaboradora.
        nuevo.setRol(Rol.COLABORADOR);
        nuevo.setContrasenaCifrada(cifrador.encode(datos.contrasena()));
        return usuarioRepository.save(nuevo);
    }

    public Usuario iniciarSesion(InicioSesion datos) {
        Optional<Usuario> encontrado = usuarioRepository.findByCorreo(normalizarCorreo(datos.correo()));
        if (encontrado.isEmpty()) {
            throw new CredencialesInvalidasException();
        }
        Usuario usuario = encontrado.get();
        // matches cifra lo que escribió la persona y lo compara con lo guardado.
        if (!cifrador.matches(datos.contrasena(), usuario.getContrasenaCifrada())) {
            throw new CredencialesInvalidasException();
        }
        return usuario;
    }

    public Usuario buscarPorId(Long id) {
        Optional<Usuario> encontrado = usuarioRepository.findById(id);
        if (encontrado.isEmpty()) {
            throw new UsuarioNoEncontradoException(id);
        }
        return encontrado.get();
    }

    // ---------- Perfil (solo la propia cuenta) ----------

    public Usuario actualizarPerfil(Long id, Long idSolicitante, ActualizacionPerfil datos) {
        verificarMismoUsuario(id, idSolicitante);
        Usuario usuario = buscarPorId(id);
        usuario.setNombre(datos.nombre().trim());
        usuario.setOrganizacion(datos.organizacion().trim());
        return usuarioRepository.save(usuario);
    }

    public void cambiarContrasena(Long id, Long idSolicitante, CambioContrasena datos) {
        verificarMismoUsuario(id, idSolicitante);
        Usuario usuario = buscarPorId(id);
        if (!cifrador.matches(datos.contrasenaActual(), usuario.getContrasenaCifrada())) {
            throw new DatoIncorrectoException("La contraseña actual no es correcta");
        }
        usuario.setContrasenaCifrada(cifrador.encode(datos.contrasenaNueva()));
        usuarioRepository.save(usuario);
    }

    // ---------- Recuperación de contraseña ----------

    public RespuestaRecuperacion solicitarRecuperacion(String correoEscrito) {
        Usuario usuario = buscarPorCorreoParaRecuperar(correoEscrito);
        // Número al azar de 6 cifras, con ceros a la izquierda (ej: 004821).
        String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoVence(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA_CODIGO));
        usuarioRepository.save(usuario);
        return new RespuestaRecuperacion(
                "Te enviamos un código de recuperación", codigo, MINUTOS_VIGENCIA_CODIGO);
    }

    public void confirmarRecuperacion(ConfirmacionRecuperacion datos) {
        Usuario usuario = buscarPorCorreoParaRecuperar(datos.correo());
        if (!codigoVigente(usuario, datos.codigo())) {
            throw new DatoIncorrectoException("El código es incorrecto o ya venció");
        }
        usuario.setContrasenaCifrada(cifrador.encode(datos.contrasenaNueva()));
        // El código se borra para que no sirva una segunda vez.
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoVence(null);
        usuarioRepository.save(usuario);
    }

    // ---------- Administración (solo ADMINISTRADOR) ----------

    public List<Usuario> listarTodos(Long idSolicitante) {
        verificarAdministrador(idSolicitante);
        return usuarioRepository.findAll();
    }

    public Usuario cambiarRol(Long id, Long idSolicitante, Rol rolNuevo) {
        verificarAdministrador(idSolicitante);
        if (id.equals(idSolicitante)) {
            throw new DatoIncorrectoException("No puedes cambiar tu propio rol");
        }
        if (rolNuevo == Rol.VISITANTE) {
            throw new DatoIncorrectoException("Visitante es el rol sin cuenta: no se asigna a usuarios");
        }
        Usuario usuario = buscarPorId(id);
        usuario.setRol(rolNuevo);
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id, Long idSolicitante) {
        verificarAdministrador(idSolicitante);
        if (id.equals(idSolicitante)) {
            throw new DatoIncorrectoException("No puedes eliminar tu propia cuenta");
        }
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    // ---------- Reglas internas ----------

    // El correo se guarda y se busca sin espacios y en minúsculas: "Ana@Correo.cl " = "ana@correo.cl".
    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }

    private Usuario buscarPorCorreoParaRecuperar(String correoEscrito) {
        Optional<Usuario> encontrado = usuarioRepository.findByCorreo(normalizarCorreo(correoEscrito));
        if (encontrado.isEmpty()) {
            throw new DatoIncorrectoException("No hay una cuenta con ese correo");
        }
        return encontrado.get();
    }

    private boolean codigoVigente(Usuario usuario, String codigoEscrito) {
        if (usuario.getCodigoRecuperacion() == null) {
            return false;
        }
        if (!usuario.getCodigoRecuperacion().equals(codigoEscrito)) {
            return false;
        }
        return LocalDateTime.now().isBefore(usuario.getCodigoVence());
    }

    // Una persona solo puede cambiar su propio perfil y su propia contraseña.
    private void verificarMismoUsuario(Long id, Long idSolicitante) {
        if (!id.equals(idSolicitante)) {
            throw new AccesoDenegadoException("Solo puedes modificar tu propia cuenta");
        }
    }

    private void verificarAdministrador(Long idSolicitante) {
        Usuario solicitante = buscarPorId(idSolicitante);
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            throw new AccesoDenegadoException("Esta acción es solo para administradores");
        }
    }
}
