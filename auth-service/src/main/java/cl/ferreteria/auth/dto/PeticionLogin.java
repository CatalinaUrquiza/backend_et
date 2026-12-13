package cl.ferreteria.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Lo que manda el formulario de inicio de sesion.
 *
 * Aqui NO se valida el dominio del correo. Al entrar solo interesa si las
 * credenciales calzan; la regla de dominios se aplica al crear la cuenta.
 * Ademas, si el servidor respondiera "ese correo no tiene un dominio valido"
 * estaria contando quien existe y quien no.
 */
public record PeticionLogin(

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100)
        String correo,

        @NotBlank(message = "La clave es obligatoria")
        String clave) {
}
