package cl.ferreteria.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Una linea del carrito que llega desde la tienda.
 *
 * Fijarse en lo que NO viene: el precio.
 *
 * Es lo mas importante de todo el servicio. El carrito manda solo el codigo
 * del producto y cuantas unidades; el precio lo consulta el servidor al
 * catalogo. Si el precio llegara desde el navegador, cualquiera podria
 * cambiarlo con las herramientas de desarrollador y comprar en $1.
 */
public record ItemCompra(

        @NotBlank(message = "El código del producto es obligatorio")
        String id,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer cantidad) {
}
