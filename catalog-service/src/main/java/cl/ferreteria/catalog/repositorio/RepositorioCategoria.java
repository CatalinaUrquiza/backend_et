package cl.ferreteria.catalog.repositorio;

import cl.ferreteria.catalog.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a la tabla "categorias". */
@Repository
public interface RepositorioCategoria extends JpaRepository<Categoria, String> {

    /** Las categorias vigentes, en orden alfabetico, para el menu de la tienda. */
    List<Categoria> findByActivaTrueOrderByNombreAsc();

    /** Revisa si el nombre ya esta tomado (no se permiten dos iguales). */
    boolean existsByNombreIgnoreCase(String nombre);
}
