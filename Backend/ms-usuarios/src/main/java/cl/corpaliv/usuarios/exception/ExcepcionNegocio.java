package cl.corpaliv.usuarios.exception;

import org.springframework.http.HttpStatus;

// Clase base (abstracta) de los errores de negocio de este microservicio.
// Cada subclase hereda de aquí y define su propio código HTTP en getEstadoHttp().
// Polimorfismo: ManejadorErrores atrapa ExcepcionNegocio sin saber cuál es,
// llama a getEstadoHttp() y cada subclase responde con su código (401, 403, 404...).
public abstract class ExcepcionNegocio extends RuntimeException {

    protected ExcepcionNegocio(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getEstadoHttp();
}
