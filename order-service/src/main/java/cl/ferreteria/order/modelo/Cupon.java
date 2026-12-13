package cl.ferreteria.order.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Un cupon de descuento. Hoy solo existe MAESTRO10, de 10%. */
@Entity
@Table(name = "cupones")
public class Cupon {

    @Id
    @Column(name = "codigo", length = 30)
    private String codigo;

    @Column(name = "porcentaje", nullable = false)
    private int porcentaje;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public Cupon() {
    }

    public String getCodigo() {
        return codigo;
    }

    public int getPorcentaje() {
        return porcentaje;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setPorcentaje(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
