package cl.ferreteria.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Cambio de estado de una boleta desde el panel. */
public record PeticionEstado(

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "Pendiente|Enviada|Entregada|Cancelada",
                 message = "El estado debe ser Pendiente, Enviada, Entregada o Cancelada")
        String estado) {
}
