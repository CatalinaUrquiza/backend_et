package cl.ferreteria.order.dto;

import cl.ferreteria.order.modelo.Boleta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Una boleta completa, como la devuelve la API.
 * Los nombres calzan con la interfaz Orden de src/utils/tipos.ts.
 */
public record BoletaRespuesta(
        Long numero,
        String codigoOrden,
        LocalDateTime fecha,
        String correo,
        String nombre,
        String entrega,
        String direccion,
        List<DetalleRespuesta> items,
        BigDecimal subtotal,
        BigDecimal descuento,
        String cupon,
        BigDecimal total,
        String estado) {

    public static BoletaRespuesta de(Boleta b) {
        return new BoletaRespuesta(
                b.getNumero(),
                b.getCodigoOrden(),
                b.getFecha(),
                b.getCorreo(),
                b.getNombre(),
                b.getEntrega(),
                b.getDireccion(),
                b.getDetalles().stream().map(DetalleRespuesta::de).toList(),
                b.getSubtotal(),
                b.getDescuento(),
                b.getCupon(),
                b.getTotal(),
                b.getEstado());
    }
}
