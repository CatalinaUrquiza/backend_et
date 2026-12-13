package cl.ferreteria.order.dto;

import cl.ferreteria.order.modelo.DetalleBoleta;

import java.math.BigDecimal;

/**
 * Una linea de la boleta, como la devuelve la API.
 * Los nombres de los campos calzan con ItemOrden de src/utils/tipos.ts.
 */
public record DetalleRespuesta(
        String id,
        String nombre,
        BigDecimal precio,
        int cantidad,
        BigDecimal subtotal) {

    public static DetalleRespuesta de(DetalleBoleta d) {
        return new DetalleRespuesta(
                d.getProductoCodigo(), d.getNombre(),
                d.getPrecio(), d.getCantidad(), d.getSubtotal());
    }
}
