package cl.ferreteria.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos que un usuario puede cambiar de SU PROPIO perfil.
 *
 * Fijarse en lo que NO esta: correo, RUN y rol. Eso es a proposito. Si el rol
 * estuviera aqui, cualquier cliente podria ascenderse a administrador llamando
 * al endpoint de su propio perfil. El rol solo lo cambia un ADMIN, por otro
 * endpoint distinto.
 */
public record PeticionPerfil(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,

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
