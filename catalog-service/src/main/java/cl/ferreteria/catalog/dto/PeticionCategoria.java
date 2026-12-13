package cl.ferreteria.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario de categorias.
 *
 * El id es opcional: si no viene, el servicio lo genera a partir del nombre
 * ("Gasfitería Fina" -> "gasfiteria-fina"), igual que hace hoy el frontend
 * en la funcion crearId de src/datos/categorias.js.
 */
public record PeticionCategoria(

        @Size(max = 50, message = "El identificador no puede superar los 50 caracteres")
        String id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre) {
}
