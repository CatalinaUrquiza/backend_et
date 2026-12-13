package cl.ferreteria.catalog.repositorio;

import cl.ferreteria.catalog.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla "productos".
 *
 * Casi todo se resuelve con el nombre del metodo. Solo el buscador de la
 * tienda lleva una consulta escrita a mano, porque combina varios filtros
 * que pueden venir vacios.
 */
@Repository
public interface RepositorioProducto extends JpaRepository<Producto, String> {

    /** Catalogo completo de la tienda. */
    List<Producto> findByActivoTrueOrderByNombreAsc();

    /** Productos de una categoria. */
    List<Producto> findByCategoriaIdAndActivoTrueOrderByNombreAsc(String categoriaId);

    /** Pagina de ofertas: los que tienen precio rebajado. */
    List<Producto> findByPrecioOfertaIsNotNullAndActivoTrueOrderByNombreAsc();

    /** Cuantos productos vigentes hay, para la tarjeta del dashboard. */
    long countByActivoTrue();

    /** Si una categoria tiene productos, no se puede eliminar. */
    boolean existsByCategoriaIdAndActivoTrue(String categoriaId);

    /**
     * Productos cuyo stock llego al minimo. Es el "listado de productos
     * criticos" que aparece en el diagrama del panel de administracion.
     */
    @Query("""
           SELECT p FROM Producto p
           WHERE p.activo = true
             AND p.stockCritico IS NOT NULL
             AND p.stock <= p.stockCritico
           ORDER BY p.stock ASC
           """)
    List<Producto> buscarConStockCritico();

    /**
     * Buscador de la tienda. Cada filtro que venga en null se ignora, por eso
     * cada condicion empieza con ":algo IS NULL OR ...".
     *
     * Se escribe en JPQL (sobre las clases Java) y no en SQL. Los valores
     * viajan como parametros (:texto, :categoria), nunca pegados dentro del
     * texto de la consulta: asi no se puede colar una inyeccion SQL.
     */
    @Query("""
           SELECT p FROM Producto p
           WHERE p.activo = true
             AND (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                                 OR LOWER(p.marca)  LIKE LOWER(CONCAT('%', :texto, '%')))
             AND (:categoria IS NULL OR p.categoria.id = :categoria)
             AND (:marca IS NULL OR LOWER(p.marca) = LOWER(:marca))
             AND (:soloOfertas = false OR p.precioOferta IS NOT NULL)
           ORDER BY p.nombre ASC
           """)
    List<Producto> buscar(@Param("texto") String texto,
                          @Param("categoria") String categoria,
                          @Param("marca") String marca,
                          @Param("soloOfertas") boolean soloOfertas);

    /** Marcas distintas, para llenar el filtro de marcas de la tienda. */
    @Query("SELECT DISTINCT p.marca FROM Producto p "
         + "WHERE p.activo = true AND p.marca IS NOT NULL ORDER BY p.marca")
    List<String> listarMarcas();
}
