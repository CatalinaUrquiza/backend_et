package cl.ferreteria.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cambio de clave del propio usuario.
 *
 * Se pide la clave actual a proposito: si alguien dejo la sesion abierta en un
 * computador prestado, no puede cambiar la clave sin conocer la anterior.
 */
public record PeticionCambiarClave(

        @NotBlank(message = "Debe escribir su clave actual")
        String claveActual,

        @NotBlank(message = "Debe escribir la clave nueva")
        @Size(min = 4, max = 10, message = "La clave debe tener entre 4 y 10 caracteres")
        String claveNueva) {
}
