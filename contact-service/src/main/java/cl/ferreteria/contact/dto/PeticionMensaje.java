package cl.ferreteria.contact.dto;

import cl.ferreteria.comun.validacion.CorreoPermitido;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos validados que envía el formulario público de contacto. */
public record PeticionMensaje(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        @CorreoPermitido
        String correo,

        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 500, message = "El comentario no puede superar los 500 caracteres")
        String comentario) {
}
