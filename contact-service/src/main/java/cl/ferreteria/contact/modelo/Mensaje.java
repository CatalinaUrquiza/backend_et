package cl.ferreteria.contact.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Un mensaje enviado desde el formulario de contacto de la tienda. */
@Entity
@Table(name = "mensajes")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "correo", nullable = false, length = 100)
    private String correo;

    @Column(name = "comentario", nullable = false, length = 500)
    private String comentario;

    @Column(name = "leido", nullable = false)
    private boolean leido;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    public Mensaje() {
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getComentario() {
        return comentario;
    }

    public boolean isLeido() {
        return leido;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public void setLeido(boolean leido) {
        this.leido = leido;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}
