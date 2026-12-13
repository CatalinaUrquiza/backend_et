package cl.ferreteria.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Token de refresco que el frontend manda cuando su token de acceso vencio.
 * La pauta pide explicitamente "generacion, verificacion y RENOVACION" de
 * tokens: esta es la renovacion.
 */
public record PeticionRefresco(

        @NotBlank(message = "El token de refresco es obligatorio")
        String refresco) {
}
