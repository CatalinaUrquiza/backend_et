package cl.ferreteria.auth.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Un usuario del sistema. Representa una fila de la tabla "usuarios".
 *
 * No se usa Lombok a proposito: los getters y setters estan escritos a mano
 * para que todo el codigo sea visible y se pueda explicar en la defensa.
 *
 * La tabla la crea Flyway (V1__crear_usuarios.sql), no Hibernate. La propiedad
 * spring.jpa.hibernate.ddl-auto=validate solo revisa que esta clase y la tabla
 * real digan lo mismo; si no calzan, el servicio no arranca.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "run", nullable = false, unique = true, length = 9)
    private String run;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "correo", nullable = false, unique = true, length = 100)
    private String correo;

    /** Huella BCrypt. Nunca guarda la clave tal como se escribio. */
    @Column(name = "clave", nullable = false, length = 100)
    private String clave;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "region", nullable = false, length = 100)
    private String region;

    @Column(name = "comuna", nullable = false, length = 100)
    private String comuna;

    @Column(name = "direccion", nullable = false, length = 300)
    private String direccion;

    /** ADMIN, VENDEDOR o CLIENTE. */
    @Column(name = "rol", nullable = false, length = 20)
    private String rol;

    /** false = usuario dado de baja. La fila se conserva. */
    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    /** JPA necesita un constructor vacio para armar el objeto al leer la fila. */
    public Usuario() {
    }

    /** Se ejecuta solo, justo antes del primer INSERT. */
    @PrePersist
    public void antesDeGuardar() {
        if (creadoEn == null) {
            creadoEn = LocalDateTime.now();
        }
    }

    // ---- Lectura ----

    public Long getId() {
        return id;
    }

    public String getRun() {
        return run;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public String getClave() {
        return clave;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getRegion() {
        return region;
    }

    public String getComuna() {
        return comuna;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    // ---- Escritura ----

    public void setRun(String run) {
        this.run = run;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setComuna(String comuna) {
        this.comuna = comuna;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
