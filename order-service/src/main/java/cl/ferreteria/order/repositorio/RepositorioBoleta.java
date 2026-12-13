package cl.ferreteria.order.repositorio;

import cl.ferreteria.order.modelo.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/** Acceso a la tabla "boletas". */
@Repository
public interface RepositorioBoleta extends JpaRepository<Boleta, Long> {

    /** Todas las boletas, la mas reciente primero. Para el panel. */
    List<Boleta> findAllByOrderByFechaDesc();

    /** Las compras de una persona. Para "mis compras" y el historial. */
    List<Boleta> findByCorreoOrderByFechaDesc(String correo);

    /** Boletas en un estado (Pendiente, Enviada...). */
    List<Boleta> findByEstadoOrderByFechaDesc(String estado);

    /**
     * Dinero vendido. Las canceladas no se cuentan: una venta anulada no es
     * un ingreso.
     */
    @Query("SELECT COALESCE(SUM(b.total), 0) FROM Boleta b WHERE b.estado <> 'Cancelada'")
    BigDecimal sumarVentas();

    /** Cuantas boletas hay sin contar las anuladas. */
    @Query("SELECT COUNT(b) FROM Boleta b WHERE b.estado <> 'Cancelada'")
    long contarVentas();

    /**
     * Ventas agrupadas por estado, para el reporte del panel.
     * Devuelve filas de dos columnas: el estado y cuantas boletas tiene.
     */
    @Query("SELECT b.estado, COUNT(b) FROM Boleta b GROUP BY b.estado")
    List<Object[]> contarPorEstado();

    /**
     * Los productos mas vendidos. Suma las cantidades del detalle y las
     * ordena de mayor a menor.
     */
    @Query("""
           SELECT d.productoCodigo, d.nombre, SUM(d.cantidad), SUM(d.subtotal)
           FROM DetalleBoleta d
           WHERE d.boleta.estado <> 'Cancelada'
           GROUP BY d.productoCodigo, d.nombre
           ORDER BY SUM(d.cantidad) DESC
           """)
    List<Object[]> productosMasVendidos();
}
