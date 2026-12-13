package cl.ferreteria.auth.dto;

import cl.ferreteria.auth.modelo.Usuario;

import java.time.LocalDate;

/**
 * Lo que la API devuelve cuando habla de un usuario.
 *
 * La razon de que exista esta clase, en vez de devolver la entidad Usuario
 * directo, es una sola: aqui NO esta el campo "clave". Si devolvieramos la
 * entidad, la huella BCrypt viajaria en cada respuesta y quedaria a la vista
 * en la consola del navegador.
 */
public record UsuarioRespuesta(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        String rol,
        boolean activo) {

    /** Copia los datos de la entidad, dejando la clave fuera. */
    public static UsuarioRespuesta de(Usuario usuario) {
        return new UsuarioRespuesta(
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getFechaNacimiento(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getDireccion(),
                usuario.getRol(),
                usuario.isActivo());
    }
}
