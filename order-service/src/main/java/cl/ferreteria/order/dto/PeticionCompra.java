package cl.ferreteria.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Lo que manda la pantalla de pago.
 *
 * Son los mismos campos de DatosCliente en src/utils/tipos.ts del frontend,
 * mas la lista de productos y la respuesta del banco.
 *
 * La direccion no lleva @NotBlank porque solo se exige cuando la entrega es
 * "despacho". Esa revision se hace en el servicio, donde se puede mirar el
 * tipo de entrega. Es la misma regla que ya aplica validarCliente() en el
 * frontend.
 */
public record PeticionCompra(

        @NotEmpty(message = "El carrito está vacío")
        @Valid
        List<ItemCompra> items,

        @NotBlank(message = "Debe ingresar su nombre")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @NotBlank(message = "Debe ingresar sus apellidos")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,

        @NotBlank(message = "Debe ingresar su correo")
        @Email(message = "El correo no es válido")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        String correo,

        @NotBlank(message = "Debe elegir el tipo de entrega")
        @Pattern(regexp = "despacho|retiro",
                 message = "La entrega debe ser 'despacho' o 'retiro'")
        String entrega,

        // Solo obligatorios si la entrega es 'despacho'.
        @Size(max = 300, message = "La calle no puede superar los 300 caracteres")
        String calle,

        @Size(max = 100)
        String departamento,

        @Size(max = 100)
        String region,

        @Size(max = 100)
        String comuna,

        @Size(max = 300, message = "Las indicaciones no pueden superar los 300 caracteres")
        String indicaciones,

        /** Codigo del cupon. Vacio o null si no se usa ninguno. */
        @Size(max = 30)
        String cupon,

        /**
         * Respuesta del banco. Como no hay pasarela de pago real, la elige el
         * usuario en la pantalla de pago, igual que hoy en el frontend.
         * Aunque venga en true, la compra falla si no alcanza el stock.
         */
        boolean aprobado) {
}
