package cl.ferreteria.auth.repositorio;

import cl.ferreteria.auth.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla "usuarios".
 *
 * No hay que escribir el SQL: Spring Data lee el NOMBRE del metodo y arma
 * sola la consulta. Por ejemplo, findByCorreo se convierte en
 * "SELECT * FROM usuarios WHERE correo = ?".
 *
 * JpaRepository ya trae lo basico: guardar, buscar por id, listar y borrar.
 */
@Repository
public interface RepositorioUsuario extends JpaRepository<Usuario, Long> {

    /** Busca por correo. Lo usa el login. */
    Optional<Usuario> findByCorreo(String correo);

    /** true si el correo ya esta tomado. Lo usa el registro. */
    boolean existsByCorreo(String correo);

    /** true si el RUN ya esta tomado. */
    boolean existsByRun(String run);

    /** Lista solo los usuarios vigentes, ordenados por apellido. */
    List<Usuario> findByActivoTrueOrderByApellidosAsc();

    /** Cuenta los usuarios vigentes. Lo usa el reporte del dashboard. */
    long countByActivoTrue();

    /** Cuenta por rol, para no quedarse nunca sin administradores. */
    long countByRolAndActivoTrue(String rol);
}
