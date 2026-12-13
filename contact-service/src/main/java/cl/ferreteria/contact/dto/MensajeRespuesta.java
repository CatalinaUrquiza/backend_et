package cl.ferreteria.contact.dto;

import cl.ferreteria.contact.modelo.Mensaje;

import java.time.LocalDateTime;

/** Campos que se muestran en el panel para administrar mensajes recibidos. */
public record MensajeRespuesta(
        Long id,
        String nombre,
        String correo,
        String comentario,
        boolean leido,
        LocalDateTime creadoEn) {

    public static MensajeRespuesta de(Mensaje mensaje) {
        return new MensajeRespuesta(
                mensaje.getId(),
                mensaje.getNombre(),
                mensaje.getCorreo(),
                mensaje.getComentario(),
                mensaje.isLeido(),
                mensaje.getCreadoEn());
    }
}
