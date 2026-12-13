package cl.ferreteria.comun.validacion;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Revisa que el correo tenga forma valida y termine en uno de los tres
 * dominios autorizados.
 */
public class ValidadorCorreo implements ConstraintValidator<CorreoPermitido, String> {

    /** Los unicos dominios que acepta el sistema, segun la pauta. */
    private static final List<String> DOMINIOS =
            List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    /** Forma general de un correo: algo + @ + algo + . + algo */
    private static final Pattern FORMA = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    @Override
    public boolean isValid(String correo, ConstraintValidatorContext contexto) {
        // Si viene vacio no opinamos: de eso se encarga @NotBlank.
        if (correo == null || correo.isBlank()) {
            return true;
        }

        String limpio = correo.trim().toLowerCase();

        if (!FORMA.matcher(limpio).matches()) {
            return false;
        }

        return DOMINIOS.stream().anyMatch(limpio::endsWith);
    }
}
