package cl.corpaliv.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Crea el objeto que cifra y compara contraseñas. Spring lo entrega a quien lo pida
// en su constructor (el servicio y el cargador de usuarios).
@Configuration
public class ConfiguracionSeguridad {

    // BCrypt: cifrado de un solo sentido con "sal" aleatoria. La misma contraseña
    // cifrada dos veces da textos distintos, y no se puede descifrar: solo comparar.
    @Bean
    public PasswordEncoder cifradorContrasenas() {
        return new BCryptPasswordEncoder();
    }
}
