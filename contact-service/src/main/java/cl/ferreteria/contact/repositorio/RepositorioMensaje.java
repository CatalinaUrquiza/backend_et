package cl.ferreteria.contact.repositorio;

import cl.ferreteria.contact.modelo.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Consultas de la tabla de mensajes. */
@Repository
public interface RepositorioMensaje extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findAllByOrderByCreadoEnDesc();

    List<Mensaje> findByLeidoFalseOrderByCreadoEnDesc();

    long countByLeidoFalse();
}
