package cl.ferreteria.comun.errores;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato unico de error para los cuatro servicios. Asi el frontend siempre
 * recibe la misma forma y puede mostrar el mensaje sin preguntarse quien
 * respondio.
 *
 * Ejemplo de lo que ve el frontend:
 * {
 *   "estado": 400,
 *   "mensaje": "Hay campos con errores",
 *   "errores": { "correo": "Solo se aceptan correos duoc.cl o gmail.com" },
 *   "ruta": "/api/v1/auth/registro",
 *   "momento": "2026-12-12T21:30:00"
 * }
 *
 * Es un "record": una clase de Java que solo guarda datos. El propio lenguaje
 * le crea el constructor y los metodos de lectura, por eso no lleva getters
 * escritos a mano ni necesita ninguna libreria externa.
 *
 * @param estado  codigo HTTP (400, 401, 403, 404, 409, 500...)
 * @param mensaje explicacion corta y en espanol
 * @param errores errores por campo; va en null cuando no aplica
 * @param ruta    endpoint que fallo
 * @param momento fecha y hora en que ocurrio
 */
public record RespuestaError(
        int estado,
        String mensaje,
        Map<String, String> errores,
        String ruta,
        LocalDateTime momento) {

    /** Error simple, sin detalle por campo. */
    public static RespuestaError de(int estado, String mensaje, String ruta) {
        return new RespuestaError(estado, mensaje, null, ruta, LocalDateTime.now());
    }

    /** Error de validacion, con el detalle de cada campo que vino malo. */
    public static RespuestaError deCampos(int estado, String mensaje,
                                          Map<String, String> errores, String ruta) {
        return new RespuestaError(estado, mensaje, errores, ruta, LocalDateTime.now());
    }
}
