package cl.ferreteria.auth.controlador;

import cl.ferreteria.auth.dto.PeticionCambiarRol;
import cl.ferreteria.auth.dto.PeticionUsuario;
import cl.ferreteria.auth.dto.UsuarioRespuesta;
import cl.ferreteria.auth.servicio.ServicioUsuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Mantenedor de usuarios del panel de administracion.
 *
 * TODO el controlador es solo para ADMIN: la anotacion @PreAuthorize esta
 * puesta sobre la clase, asi que vale para los seis endpoints de abajo. Si se
 * agrega uno nuevo, queda protegido solo, sin que nadie tenga que acordarse.
 *
 * Por que @PreAuthorize y no una lista de rutas en la configuracion: el
 * permiso queda escrito al lado del codigo que protege. Asi no pasa lo de la
 * entrega anterior, donde la configuracion de seguridad y los controladores
 * se desincronizaron.
 *
 * Aqui estan las cuatro operaciones CRUD que pide la pauta:
 *   GET (leer), POST (crear), PUT (actualizar) y DELETE (eliminar).
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Mantenedor de usuarios. Solo para ADMIN.")
public class ControladorUsuario {

    private final ServicioUsuario servicio;

    public ControladorUsuario(ServicioUsuario servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios",
               description = "Devuelve los usuarios vigentes, ordenados por apellido.")
    public ResponseEntity<List<UsuarioRespuesta>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un usuario")
    public ResponseEntity<UsuarioRespuesta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.buscar(id));
    }

    @GetMapping("/total")
    @Operation(summary = "Contar usuarios",
               description = "Total de usuarios vigentes, para el dashboard.")
    public ResponseEntity<Long> contar() {
        return ResponseEntity.ok(servicio.contar());
    }

    @PostMapping
    @Operation(summary = "Crear un usuario",
               description = "El administrador elige el rol. La clave es obligatoria.")
    public ResponseEntity<UsuarioRespuesta> crear(
            @Valid @RequestBody PeticionUsuario peticion) {

        UsuarioRespuesta creado = servicio.crear(peticion);
        // 201 con la direccion del recurso nuevo, como corresponde en REST.
        return ResponseEntity.created(URI.create("/api/v1/usuarios/" + creado.id()))
                .body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un usuario",
               description = "Si la clave viene vacía, se conserva la actual.")
    public ResponseEntity<UsuarioRespuesta> editar(
            @PathVariable Long id,
            @Valid @RequestBody PeticionUsuario peticion) {

        return ResponseEntity.ok(servicio.editar(id, peticion));
    }

    @PatchMapping("/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario",
               description = "No permite dejar el sistema sin administradores.")
    public ResponseEntity<UsuarioRespuesta> cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody PeticionCambiarRol peticion) {

        return ResponseEntity.ok(servicio.cambiarRol(id, peticion.rol()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja a un usuario",
               description = "Borrado lógico: la fila se conserva y se marca "
                           + "como inactiva, para no romper sus boletas.")
    public ResponseEntity<Void> desactivar(
            @PathVariable Long id,
            @AuthenticationPrincipal String correoDeQuienPide) {

        servicio.desactivar(id, correoDeQuienPide);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
