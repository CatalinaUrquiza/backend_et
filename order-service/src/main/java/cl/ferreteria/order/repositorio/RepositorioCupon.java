package cl.ferreteria.order.repositorio;

import cl.ferreteria.order.modelo.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Acceso a la tabla "cupones". */
@Repository
public interface RepositorioCupon extends JpaRepository<Cupon, String> {

    /** Busca un cupon vigente por su codigo. */
    Optional<Cupon> findByCodigoAndActivoTrue(String codigo);
}
