package cl.ferreteria.catalog.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Una categoria de productos. Es una fila de la tabla "categorias".
 *
 * El id lo escribe el usuario (o se genera a partir del nombre), no lo pone
 * la base: por eso no lleva @GeneratedValue como si lo lleva Usuario.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    /** Identificador corto y sin acentos: construccion, pinturas, jardin... */
    @Id
    @Column(name = "id", length = 50)
    private String id;

    /** Nombre que se muestra en la tienda. */
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    /** false = categoria dada de baja. La fila se conserva. */
    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    public Categoria() {
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
