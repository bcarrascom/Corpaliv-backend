package cl.corpaliv.usuarios.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Persona con cuenta en la app. Hibernate crea la tabla "usuarios" a partir de esta clase.
// Las validaciones de lo que escribe la persona están en los DTO de la carpeta dto,
// porque el JSON que llega (con la contraseña en texto) no es igual a esta tabla.
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // unique = true: la BD no deja dos cuentas con el mismo correo.
    @Column(nullable = false, length = 100, unique = true)
    private String correo;

    @Column(nullable = false, length = 100)
    private String organizacion;

    // Se guarda el rol como texto ("COLABORADOR") y no como número,
    // así la tabla se entiende al mirarla y no se rompe si se reordena el enum.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // Contraseña cifrada con BCrypt. @JsonIgnore: nunca sale en las respuestas JSON.
    @JsonIgnore
    @Column(nullable = false, length = 100)
    private String contrasenaCifrada;

    // Código de recuperación de contraseña y hasta cuándo sirve. null = no hay uno pedido.
    @JsonIgnore
    @Column(length = 6)
    private String codigoRecuperacion;

    @JsonIgnore
    private LocalDateTime codigoVence;

    // JPA necesita un constructor vacío para crear el objeto al leer de la BD.
    public Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(String organizacion) {
        this.organizacion = organizacion;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getContrasenaCifrada() {
        return contrasenaCifrada;
    }

    public void setContrasenaCifrada(String contrasenaCifrada) {
        this.contrasenaCifrada = contrasenaCifrada;
    }

    public String getCodigoRecuperacion() {
        return codigoRecuperacion;
    }

    public void setCodigoRecuperacion(String codigoRecuperacion) {
        this.codigoRecuperacion = codigoRecuperacion;
    }

    public LocalDateTime getCodigoVence() {
        return codigoVence;
    }

    public void setCodigoVence(LocalDateTime codigoVence) {
        this.codigoVence = codigoVence;
    }
}
