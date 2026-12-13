package cl.ferreteria.comun.errores;

import org.springframework.http.HttpStatus;

/**
 * Error esperable de las reglas del negocio, no una falla del programa.
 *
 * Ejemplos de uso en las fases siguientes:
 *   throw new ExcepcionNegocio(HttpStatus.CONFLICT, "El correo ya esta registrado");
 *   throw new ExcepcionNegocio(HttpStatus.NOT_FOUND, "El producto MC001 no existe");
 *   throw new ExcepcionNegocio(HttpStatus.BAD_REQUEST, "Stock insuficiente");
 *
 * La ventaja de tener una sola excepcion con su codigo HTTP adentro es que el
 * ManejadorErrores la traduce sola, sin un "if" por cada caso.
 */
public class ExcepcionNegocio extends RuntimeException {

    private final HttpStatus estado;

    public ExcepcionNegocio(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    /** Atajo para el caso mas comun: datos invalidos (400). */
    public ExcepcionNegocio(String mensaje) {
        this(HttpStatus.BAD_REQUEST, mensaje);
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
