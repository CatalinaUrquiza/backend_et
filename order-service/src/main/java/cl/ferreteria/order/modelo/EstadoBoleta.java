package cl.ferreteria.order.modelo;

import java.util.List;

/**
 * Los cuatro estados por los que pasa una boleta.
 * Son los mismos que ya usaba el frontend en src/datos/ordenes.js.
 */
public final class EstadoBoleta {

    /** Recien comprada. Es el estado con el que nace toda boleta. */
    public static final String PENDIENTE = "Pendiente";

    public static final String ENVIADA = "Enviada";
    public static final String ENTREGADA = "Entregada";

    /** Anulada. Al cancelar se devuelve el stock al inventario. */
    public static final String CANCELADA = "Cancelada";

    public static final List<String> TODOS =
            List.of(PENDIENTE, ENVIADA, ENTREGADA, CANCELADA);

    private EstadoBoleta() {
    }

    public static boolean esValido(String estado) {
        return TODOS.contains(estado);
    }
}
