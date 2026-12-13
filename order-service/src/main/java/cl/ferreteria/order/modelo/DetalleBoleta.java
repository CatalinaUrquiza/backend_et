package cl.ferreteria.order.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Una linea de la boleta: un producto, su precio y cuantas unidades.
 *
 * Guarda el nombre y el precio del dia de la compra. No es dato repetido por
 * descuido: una boleta no puede cambiar porque despues suba el precio.
 */
@Entity
@Table(name = "detalle_boleta")
public class DetalleBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boleta_numero", nullable = false)
    private Boleta boleta;

    /** Codigo del producto comprado (MC001, HE014...). */
    @Column(name = "producto_codigo", nullable = false, length = 20)
    private String productoCodigo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Precio unitario cobrado, ya con la oferta aplicada si la tenia. */
    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    public DetalleBoleta() {
    }

    public DetalleBoleta(String productoCodigo, String nombre,
                         BigDecimal precio, int cantidad) {
        this.productoCodigo = productoCodigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.subtotal = precio.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getId() {
        return id;
    }

    public Boleta getBoleta() {
        return boleta;
    }

    public String getProductoCodigo() {
        return productoCodigo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setBoleta(Boleta boleta) {
        this.boleta = boleta;
    }
}
