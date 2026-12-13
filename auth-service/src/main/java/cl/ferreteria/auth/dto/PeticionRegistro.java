package cl.ferreteria.auth.dto;

import cl.ferreteria.comun.validacion.CorreoPermitido;
import cl.ferreteria.comun.validacion.RunChileno;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos que manda el formulario de registro de la tienda.
 *
 * Cada regla viene del anexo de la pauta. Las mismas validaciones existen en
 * el frontend; repetirlas aca no es duplicar por gusto: el navegador se puede
 * saltar (con Postman, por ejemplo) y el servidor no.
 *
 * Quien se registra desde la tienda queda siempre como CLIENTE. El rol no se
 * recibe en este formulario justamente para que nadie pueda pedir ser ADMIN.
 */
public record PeticionRegistro(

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

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 4, max = 10, message = "La clave debe tener entre 4 y 10 caracteres")
        String clave,

        // Opcional segun la pauta, pero si viene no puede ser a futuro.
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
        String direccion) {
}
