package cl.ferreteria.comun.validacion;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Revisa que el RUN sea real, no solo que tenga el largo correcto.
 *
 * El ultimo caracter de un RUN es el digito verificador y se calcula a partir
 * de los numeros anteriores con el metodo "modulo 11". Si no calza, el RUN no
 * existe aunque este bien escrito. Por eso 12345678-9 se rechaza: su digito
 * verificador real es otro.
 *
 * Como se calcula:
 *  1. Se recorren los numeros de derecha a izquierda.
 *  2. Se multiplican por 2, 3, 4, 5, 6, 7 y se vuelve a empezar en 2.
 *  3. Se suma todo y se saca el resto de dividir por 11.
 *  4. El digito es 11 menos ese resto. Si da 11 es 0, y si da 10 es K.
 */
public class ValidadorRun implements ConstraintValidator<RunChileno, String> {

    private static final int LARGO_MINIMO = 7;
    private static final int LARGO_MAXIMO = 9;

    @Override
    public boolean isValid(String run, ConstraintValidatorContext contexto) {
        // Si viene vacio no opinamos: de eso se encarga @NotBlank.
        if (run == null || run.isBlank()) {
            return true;
        }

        String limpio = run.trim().toUpperCase();

        if (limpio.length() < LARGO_MINIMO || limpio.length() > LARGO_MAXIMO) {
            return false;
        }

        // Se separa en cuerpo (los numeros) y digito verificador (el ultimo).
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digitoRecibido = limpio.charAt(limpio.length() - 1);

        // El cuerpo tiene que ser solo numeros.
        if (!cuerpo.chars().allMatch(Character::isDigit)) {
            return false;
        }

        return digitoRecibido == calcularDigito(cuerpo);
    }

    /** Calcula el digito verificador que le corresponde al cuerpo del RUN. */
    public static char calcularDigito(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;

        // De derecha a izquierda.
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);

        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }
}
