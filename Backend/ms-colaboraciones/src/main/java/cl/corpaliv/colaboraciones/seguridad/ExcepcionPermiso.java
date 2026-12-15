package cl.corpaliv.colaboraciones.seguridad;

import org.springframework.http.HttpStatus;

// Clase base (abstracta) de los errores de permisos. Cada subclase define su código HTTP.
// ManejadorPermisos atrapa esta clase sin saber cuál subclase es (polimorfismo).
public abstract class ExcepcionPermiso extends RuntimeException {

    protected ExcepcionPermiso(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getEstadoHttp();
}
