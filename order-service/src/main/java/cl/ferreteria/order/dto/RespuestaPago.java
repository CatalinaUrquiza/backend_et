package cl.ferreteria.order.dto;

/**
 * Resultado de intentar pagar.
 *
 * Calza con lo que el frontend ya espera en su interfaz Pedido: cuando sale
 * bien muestra la boleta, y cuando falla muestra el motivo.
 *
 * @param exitoso true si la compra se completo
 * @param motivo  por que fallo; vacio cuando salio bien
 * @param boleta  la boleta generada; null cuando fallo
 */
public record RespuestaPago(boolean exitoso, String motivo, BoletaRespuesta boleta) {

    public static RespuestaPago ok(BoletaRespuesta boleta) {
        return new RespuestaPago(true, "", boleta);
    }

    public static RespuestaPago fallo(String motivo) {
        return new RespuestaPago(false, motivo, null);
    }
}
