package cl.corpaliv.usuarios.repository;

import cl.corpaliv.usuarios.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a la tabla "usuarios".
// Spring Data genera findAll, findById, save, delete, etc. Las dos de abajo son
// consultas derivadas: Spring arma el SQL leyendo el nombre del método.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // SELECT * FROM usuarios WHERE correo = ?
    Optional<Usuario> findByCorreo(String correo);

    // SELECT COUNT(*) > 0 FROM usuarios WHERE correo = ?
    boolean existsByCorreo(String correo);
}
