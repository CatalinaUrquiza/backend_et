package cl.ferreteria.catalog.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Descuento o devolucion de stock.
 *
 * Lo usa order-service: cuando se paga una compra llama a este servicio para
 * rebajar el stock, y si el pago se rechaza lo devuelve con una cantidad
 * negativa.
 *
 * @param cantidad unidades a descontar; en negativo, devuelve al inventario
 */
public record PeticionStock(

        @NotNull(message = "La cantidad es obligatoria")
        Integer cantidad) {
}
