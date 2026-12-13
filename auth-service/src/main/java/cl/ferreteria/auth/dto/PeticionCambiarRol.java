package cl.ferreteria.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Cambio de rol de un usuario. Solo lo puede hacer un ADMIN.
 */
public record PeticionCambiarRol(

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "ADMIN|VENDEDOR|CLIENTE",
                 message = "El rol debe ser ADMIN, VENDEDOR o CLIENTE")
        String rol) {
}
