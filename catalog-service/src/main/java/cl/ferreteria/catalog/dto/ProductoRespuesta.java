package cl.ferreteria.catalog.dto;

import cl.ferreteria.catalog.modelo.Producto;

import java.math.BigDecimal;

/**
 * Lo que la API devuelve de un producto.
 *
 * Los nombres de los campos son EXACTAMENTE los que ya usa el frontend en
 * src/utils/tipos.ts, asi la tienda no tiene que traducir nada al conectarse.
 *
 * Dos detalles:
 *  - En la base la llave se llama "codigo" (asi la nombra la pauta), pero
 *    aqui sale como "id", que es el nombre que usa el frontend y el que
 *    corresponde al identificador de un recurso REST.
 *  - "categoria" sale como el id de texto (construccion, pinturas), igual
 *    que en el frontend, no como un objeto anidado.
 */
public record ProductoRespuesta(
        String id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal precioOferta,
        String marca,
        String categoria,
        String categoriaNombre,
        String subcategoria,
        String unidad,
        String imagen,
        int stock,
        Integer stockCritico,
        boolean stockBajo,
        boolean activo) {

    public static ProductoRespuesta de(Producto p) {
        return new ProductoRespuesta(
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getPrecioOferta(),
                p.getMarca(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getSubcategoria(),
                p.getUnidad(),
                p.getImagen(),
                p.getStock(),
                p.getStockCritico(),
                p.isStockCritico(),
                p.isActivo());
    }
}
