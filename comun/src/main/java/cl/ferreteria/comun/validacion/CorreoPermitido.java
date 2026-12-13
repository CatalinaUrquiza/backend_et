package cl.ferreteria.comun.validacion;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un campo de correo que solo acepta los dominios que pide la pauta:
 * @duoc.cl, @profesor.duoc.cl y @gmail.com
 *
 * Se usa asi:
 *     @CorreoPermitido
 *     private String correo;
 *
 * La misma regla ya existe en el frontend (src/utils/validaciones.js). Tenerla
 * tambien aca es a proposito: el navegador se puede saltar, el servidor no.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidadorCorreo.class)
public @interface CorreoPermitido {

    String message() default "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
