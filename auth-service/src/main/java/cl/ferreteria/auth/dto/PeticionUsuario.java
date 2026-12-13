package cl.ferreteria.auth.dto;

import cl.ferreteria.comun.validacion.CorreoPermitido;
import cl.ferreteria.comun.validacion.RunChileno;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos del formulario de usuarios del panel de administracion.
 *
 * Es casi igual a PeticionRegistro, con dos diferencias:
 *  - lleva "rol", porque el administrador si puede elegirlo;
 *  - la clave es opcional al EDITAR: si se deja vacia, se conserva la actual.
 */
public record PeticionUsuario(

        @NotBlank(message = "El RUN es obligatorio")
        @RunChileno
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        @CorreoPermitido
        String correo,

        // Sin @NotBlank: al editar se puede dejar vacia para no cambiarla.
        @Size(min = 4, max = 10, message = "La clave debe tener entre 4 y 10 caracteres")
        String clave,

        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
        LocalDate fechaNacimiento,

        @NotBlank(message = "Debe seleccionar una región")
        @Size(max = 100)
        String region,

        @NotBlank(message = "Debe seleccionar una comuna")
        @Size(max = 100)
        String comuna,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres")
        String direccion,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "ADMIN|VENDEDOR|CLIENTE",
                 message = "El rol debe ser ADMIN, VENDEDOR o CLIENTE")
        String rol) {
}
