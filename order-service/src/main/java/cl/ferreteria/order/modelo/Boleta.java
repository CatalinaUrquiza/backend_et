package cl.ferreteria.order.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Una boleta de venta. Es la tabla BOLETA del modelo de la pauta.
 *
 * El numero parte en 1001 porque asi lo hacia el frontend; eso lo define la
 * base con AUTO_INCREMENT = 1001, no esta clase.
 */
@Entity
@Table(name = "boletas")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "numero")
    private Long numero;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    /** Id del usuario que compro. null si compro sin iniciar sesion. */
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "correo", nullable = false, length = 100)
    private String correo;

    @Column(name = "nombre", nullable = false, length = 160)
    private String nombre;

    /** 'despacho' o 'retiro'. */
    @Column(name = "entrega", nullable = false, length = 20)
    private String entrega;

    /** Vacia cuando se retira en tienda. */
    @Column(name = "direccion", nullable = false, length = 400)
    private String direccion = "";

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "descuento", nullable = false, precision = 12, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = "cupon", nullable = false, length = 30)
    private String cupon = "";

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = EstadoBoleta.PENDIENTE;

    /**
     * Las lineas de la boleta.
     *
     * CascadeType.ALL con orphanRemoval: al guardar la boleta se guardan
     * tambien sus lineas, en una sola operacion. No hay que acordarse de
     * guardarlas aparte.
     */
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public Boleta() {
    }

    @PrePersist
    public void antesDeGuardar() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    /** Agrega una linea y deja los dos lados de la relacion apuntandose. */
    public void agregarDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }

    /** Codigo que ve el cliente: ORDER1001. Igual que en el frontend. */
    public String getCodigoOrden() {
        return "ORDER" + numero;
    }

    // ---- Lectura ----

    public Long getNumero() {
        return numero;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEntrega() {
        return entrega;
    }

    public String getDireccion() {
        return direccion;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public String getCupon() {
        return cupon;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public List<DetalleBoleta> getDetalles() {
        return detalles;
    }

    // ---- Escritura ----

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEntrega(String entrega) {
        this.entrega = entrega;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public void setCupon(String cupon) {
        this.cupon = cupon;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
