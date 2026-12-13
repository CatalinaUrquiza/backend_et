package cl.ferreteria.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos del formulario de productos del panel de administracion.
 * Las reglas salen del anexo de la pauta.
 *
 * Que el precio minimo sea 0 y no 1 no es un descuido: la pauta dice
 * "Min: 0 (se considerará un producto FREE)".
 */
public record PeticionProducto(

        @NotBlank(message = "El código del producto es obligatorio")
        @Size(min = 3, max = 20, message = "El código debe tener al menos 3 caracteres")
        String id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        BigDecimal precio,

        // Opcional. Si viene, el servicio revisa que sea menor que el precio.
        @DecimalMin(value = "0.0", message = "El precio de oferta no puede ser negativo")
        BigDecimal precioOferta,

        @Size(max = 100, message = "La marca no puede superar los 100 caracteres")
        String marca,

        @NotBlank(message = "Debe seleccionar una categoría")
        String categoria,

        @Size(max = 100)
        String subcategoria,

        @Size(max = 50)
        String unidad,

        @Size(max = 500)
        String imagen,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        // Opcional segun la pauta.
        @Min(value = 0, message = "El stock crítico no puede ser negativo")
        Integer stockCritico) {
}
