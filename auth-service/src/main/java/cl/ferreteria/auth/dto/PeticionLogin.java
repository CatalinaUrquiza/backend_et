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
 *
 * El largo de la clave SI se valida, porque el anexo lo pide en el
 * formulario de inicio de sesion (entre 4 y 10 caracteres). Revisarlo aqui
 * ahorra una consulta a la base: una clave de 2 caracteres no puede
 * corresponder a ninguna cuenta, porque al registrarse se exige el mismo
 * largo. Esto no delata nada: es la misma regla que el formulario ya muestra
 * en pantalla antes de enviar.
 */
public record PeticionLogin(

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100)
        String correo,

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 4, max = 10, message = "La clave debe tener entre 4 y 10 caracteres")
        String clave) {
}
