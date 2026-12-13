package cl.ferreteria.catalog.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Un producto del catalogo. Es una fila de la tabla "productos".
 *
 * El identificador es el codigo (MC001, HE014...), escrito por el usuario.
 *
 * Los precios son BigDecimal y no double: con plata nunca se usan decimales
 * aproximados, porque 0.1 + 0.2 no da exactamente 0.3 y esos errores se van
 * sumando factura tras factura.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "codigo", length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    /** Precio rebajado. null = el producto no esta en oferta. */
    @Column(name = "precio_oferta", precision = 12, scale = 2)
    private BigDecimal precioOferta;

    @Column(name = "marca", length = 100)
    private String marca;

    /**
     * La categoria a la que pertenece.
     *
     * FetchType.LAZY significa que la categoria se carga solo si alguien la
     * pide. Sin eso, al listar los 85 productos se harian 85 consultas extra
     * a la tabla de categorias.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false,
                foreignKey = @jakarta.persistence.ForeignKey(name = "fk_productos_categoria"))
    private Categoria categoria;

    @Column(name = "subcategoria", length = 100)
    private String subcategoria;

    @Column(name = "unidad", length = 50)
    private String unidad;

    @Column(name = "imagen", length = 500)
    private String imagen;

    @Column(name = "stock", nullable = false)
    private int stock;

    /** Avisa cuando el stock baja de aqui. null = sin aviso. */
    @Column(name = "stock_critico")
    private Integer stockCritico;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public Producto() {
    }

    /**
     * Precio que se le cobra al cliente: el de oferta si existe, si no el normal.
     * Esta regla vive aqui para que order-service y la tienda cobren siempre lo
     * mismo, sin repetir el "if" en cada lugar.
     */
    public BigDecimal getPrecioFinal() {
        return precioOferta != null ? precioOferta : precio;
    }

    /** true si el stock llego al limite que enciende la alerta. */
    public boolean isStockCritico() {
        return stockCritico != null && stock <= stockCritico;
    }

    // ---- Lectura ----

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getPrecioOferta() {
        return precioOferta;
    }

    public String getMarca() {
        return marca;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getSubcategoria() {
        return subcategoria;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getImagen() {
        return imagen;
    }

    public int getStock() {
        return stock;
    }

    public Integer getStockCritico() {
        return stockCritico;
    }

    public boolean isActivo() {
        return activo;
    }

    // ---- Escritura ----

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public void setPrecioOferta(BigDecimal precioOferta) {
        this.precioOferta = precioOferta;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setSubcategoria(String subcategoria) {
        this.subcategoria = subcategoria;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setStockCritico(Integer stockCritico) {
        this.stockCritico = stockCritico;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
