package cl.ferreteria.order.cliente;

import java.math.BigDecimal;

/**
 * Lo que order-service necesita saber de un producto.
 *
 * Es una copia reducida de la respuesta de catalog-service: solo los campos
 * que se usan para cobrar. Los demas (imagen, marca, subcategoria) se
 * ignoran. Jackson descarta solos los campos que sobran.
 */
public record ProductoDelCatalogo(
        String id,
        String nombre,
        BigDecimal precio,
        BigDecimal precioOferta,
        int stock) {

    /**
     * Precio que se le cobra al cliente: el de oferta si existe.
     * La misma regla que aplica catalog-service en Producto.getPrecioFinal().
     */
    public BigDecimal precioFinal() {
        return precioOferta != null ? precioOferta : precio;
    }

    /** true si el producto esta en oferta (importa para la regla del cupon). */
    public boolean enOferta() {
        return precioOferta != null;
    }
}
