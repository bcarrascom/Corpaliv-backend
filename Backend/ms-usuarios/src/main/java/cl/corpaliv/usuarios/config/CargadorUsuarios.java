package cl.corpaliv.usuarios.config;

import cl.corpaliv.usuarios.model.Rol;
import cl.corpaliv.usuarios.model.Usuario;
import cl.corpaliv.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crea las cuentas de ejemplo (datos ficticios) cada vez que arranca el microservicio.
// Hace lo mismo que el data.sql de los otros microservicios, pero en Java, porque las
// contraseñas deben guardarse cifradas con BCrypt y eso no se puede escribir a mano en SQL.
// Si el correo ya existe, se salta: reiniciar no duplica cuentas ni pisa cambios.
@Component
public class CargadorUsuarios implements CommandLineRunner {

    // Contraseña de todas las cuentas de ejemplo (solo para pruebas y la defensa).
    public static final String CONTRASENA_EJEMPLO = "Corpaliv2026";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder cifrador;

    public CargadorUsuarios(UsuarioRepository usuarioRepository, PasswordEncoder cifrador) {
        this.usuarioRepository = usuarioRepository;
        this.cifrador = cifrador;
    }

    @Override
    public void run(String... argumentos) {
        crearSiNoExiste("Andrea Morales", "admin@corpaliv.cl", "CORPALIV", Rol.ADMINISTRADOR);
        crearSiNoExiste("Diego Herrera", "vinculacion@corpaliv.cl", "CORPALIV", Rol.VINCULACION);
        // Mismo correo que la solicitud de ejemplo 1 de ms-colaboraciones: así ve "sus" solicitudes.
        crearSiNoExiste("Camila Rojas", "camila.rojas@ejemplo.cl", "Empresa Ficticia SpA", Rol.COLABORADOR);
    }

    private void crearSiNoExiste(String nombre, String correo, String organizacion, Rol rol) {
        if (usuarioRepository.existsByCorreo(correo)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setOrganizacion(organizacion);
        usuario.setRol(rol);
        usuario.setContrasenaCifrada(cifrador.encode(CONTRASENA_EJEMPLO));
        usuarioRepository.save(usuario);
    }
}
