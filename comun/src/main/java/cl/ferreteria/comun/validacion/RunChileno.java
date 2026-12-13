package cl.ferreteria.comun.validacion;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un campo RUN. Se escribe sin puntos ni guion, entre 7 y 9 caracteres,
 * y el digito verificador tiene que calzar. Ejemplo valido: 190110222
 *
 * Ojo: el anexo de la pauta pone como ejemplo 19011022K, pero ese RUN no
 * pasa la revision del digito verificador (al cuerpo 19011022 le corresponde
 * el digito 2, no K). El ejemplo del anexo muestra el FORMATO, no un RUN
 * real, asi que en los mensajes usamos uno que si existe.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidadorRun.class)
public @interface RunChileno {

    String message() default "RUN inválido. Escríbalo sin puntos ni guion y revise el dígito verificador, por ejemplo 190110222";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
