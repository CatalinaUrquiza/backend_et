package cl.ferreteria.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Lo que manda el boton "Aplicar" del carrito: el codigo y lo que hay dentro.
 *
 * Hace falta el carrito completo porque la regla no depende solo del cupon:
 * si algun producto esta en oferta, el cupon no se puede usar.
 */
public record PeticionCupon(

        String codigo,

        @NotEmpty(message = "Añada productos antes de usar un cupón")
        @Valid
        List<ItemCompra> items) {
}
