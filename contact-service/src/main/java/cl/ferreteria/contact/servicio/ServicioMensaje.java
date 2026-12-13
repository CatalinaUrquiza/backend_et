package cl.ferreteria.contact.servicio;

import cl.ferreteria.contact.dto.MensajeRespuesta;
import cl.ferreteria.contact.dto.PeticionMensaje;
import cl.ferreteria.contact.modelo.Mensaje;
import cl.ferreteria.contact.repositorio.RepositorioMensaje;
import cl.ferreteria.comun.errores.ExcepcionNegocio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Reglas de negocio para recibir y administrar mensajes de contacto. */
@Service
public class ServicioMensaje {

    private final RepositorioMensaje repositorio;

    public ServicioMensaje(RepositorioMensaje repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public MensajeRespuesta crear(PeticionMensaje peticion) {
        Mensaje mensaje = new Mensaje();
        mensaje.setNombre(peticion.nombre().trim());
        mensaje.setCorreo(peticion.correo().trim());
        mensaje.setComentario(peticion.comentario().trim());
        mensaje.setLeido(false);
        mensaje.setCreadoEn(LocalDateTime.now());
        return MensajeRespuesta.de(repositorio.save(mensaje));
    }

    @Transactional(readOnly = true)
    public List<MensajeRespuesta> listar() {
        return repositorio.findAllByOrderByCreadoEnDesc()
                .stream()
                .map(MensajeRespuesta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public MensajeRespuesta buscar(Long id) {
        return MensajeRespuesta.de(obtener(id));
    }

    @Transactional(readOnly = true)
    public long contarNoLeidos() {
        return repositorio.countByLeidoFalse();
    }

    @Transactional
    public MensajeRespuesta marcarLeido(Long id) {
        Mensaje mensaje = obtener(id);
        mensaje.setLeido(true);
        return MensajeRespuesta.de(repositorio.save(mensaje));
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }

    private Mensaje obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe el mensaje " + id));
    }
}
