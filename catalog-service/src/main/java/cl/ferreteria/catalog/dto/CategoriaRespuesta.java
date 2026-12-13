package cl.ferreteria.catalog.dto;

import cl.ferreteria.catalog.modelo.Categoria;

/**
 * Lo que la API devuelve de una categoria.
 * Los campos id y nombre son los mismos que usa src/datos/categorias.js.
 */
public record CategoriaRespuesta(String id, String nombre, boolean activa) {

    public static CategoriaRespuesta de(Categoria c) {
        return new CategoriaRespuesta(c.getId(), c.getNombre(), c.isActiva());
    }
}
