package cl.ferreteria.order.dto;

import java.math.BigDecimal;

/**
 * Respuesta al boton "Aplicar" del carrito.
 *
 * Calza con ResumenCompra de src/utils/tipos.ts: cuando el cupon no sirve,
 * "motivo" explica por que, para mostrarlo bajo el campo del cupon.
 */
public record RespuestaCupon(
        boolean valido,
        String codigo,
        int porcentaje,
        String motivo,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total) {
}
