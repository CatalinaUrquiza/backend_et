package cl.ferreteria.auth.dto;

/**
 * Respuesta del login y de la renovacion de token.
 *
 * Trae los dos tokens y, de paso, los datos del usuario, para que el frontend
 * no tenga que hacer una segunda llamada solo para saber como se llama quien
 * entro ni que rol tiene.
 *
 * @param token    token de acceso, va en el encabezado Authorization
 * @param refresco token para pedir uno nuevo cuando el de acceso venza
 * @param tipo     siempre "Bearer"
 * @param expiraEn duracion del token de acceso, en segundos
 * @param usuario  datos del usuario que entro (sin la clave)
 */
public record RespuestaAutenticacion(
        String token,
        String refresco,
        String tipo,
        long expiraEn,
        UsuarioRespuesta usuario) {

    public static RespuestaAutenticacion de(String token, String refresco,
                                            long expiraEn, UsuarioRespuesta usuario) {
        return new RespuestaAutenticacion(token, refresco, "Bearer", expiraEn, usuario);
    }
}
