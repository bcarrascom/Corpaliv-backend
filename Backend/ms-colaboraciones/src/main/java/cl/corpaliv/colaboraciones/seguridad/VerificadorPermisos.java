package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.stereotype.Component;

// Reglas de permisos por rol. Los controllers lo llaman antes de una acción protegida.
// Los roles son los mismos de ms-usuarios: COLABORADOR, VINCULACION y ADMINISTRADOR.
@Component
public class VerificadorPermisos {

    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_VINCULACION = "VINCULACION";

    private final ClienteUsuarios clienteUsuarios;

    public VerificadorPermisos(ClienteUsuarios clienteUsuarios) {
        this.clienteUsuarios = clienteUsuarios;
    }

    // Cualquier cuenta válida. Devuelve el usuario para revisar más reglas después.
    public UsuarioRemoto exigirSesion(Long idSolicitante) {
        return clienteUsuarios.buscarUsuario(idSolicitante);
    }

    public UsuarioRemoto exigirAdministrador(Long idSolicitante) {
        UsuarioRemoto usuario = exigirSesion(idSolicitante);
        if (!esAdministrador(usuario)) {
            throw new AccesoDenegadoException("Esta acción es solo para administradores");
        }
        return usuario;
    }

    // Equipo de CORPALIV = Vinculación o Administrador.
    public UsuarioRemoto exigirEquipo(Long idSolicitante) {
        UsuarioRemoto usuario = exigirSesion(idSolicitante);
        if (!esEquipo(usuario)) {
            throw new AccesoDenegadoException("Esta acción es solo para el equipo de CORPALIV");
        }
        return usuario;
    }

    public boolean esAdministrador(UsuarioRemoto usuario) {
        return ROL_ADMINISTRADOR.equals(usuario.rol());
    }

    public boolean esEquipo(UsuarioRemoto usuario) {
        return esAdministrador(usuario) || ROL_VINCULACION.equals(usuario.rol());
    }

    // ¿El dato es de esta persona? Se compara el correo sin importar mayúsculas.
    public boolean esPropietario(UsuarioRemoto usuario, String correoPropietario) {
        return usuario.correo().equalsIgnoreCase(correoPropietario.trim());
    }
}
