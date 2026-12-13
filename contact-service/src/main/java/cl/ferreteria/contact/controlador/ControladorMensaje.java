package cl.ferreteria.contact.controlador;

import cl.ferreteria.contact.dto.MensajeRespuesta;
import cl.ferreteria.contact.dto.PeticionMensaje;
import cl.ferreteria.contact.servicio.ServicioMensaje;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Recepción pública de mensajes y administración exclusiva del equipo ADMIN. */
@RestController
@RequestMapping("/api/v1/mensajes")
@Tag(name = "Mensajes de contacto", description = "Recepción y administración de mensajes")
public class ControladorMensaje {

    private final ServicioMensaje servicio;

    public ControladorMensaje(ServicioMensaje servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Enviar un mensaje de contacto", description = "Público.")
    public ResponseEntity<MensajeRespuesta> crear(@Valid @RequestBody PeticionMensaje peticion) {
        MensajeRespuesta creado = servicio.crear(peticion);
        return ResponseEntity.created(URI.create("/api/v1/mensajes/" + creado.id()))
                .body(creado);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mensajes")
    public ResponseEntity<List<MensajeRespuesta>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/total")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Contar mensajes no leídos")
    public ResponseEntity<Long> contarNoLeidos() {
        return ResponseEntity.ok(servicio.contarNoLeidos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Ver un mensaje")
    public ResponseEntity<MensajeRespuesta> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.buscar(id));
    }

    @PatchMapping("/{id}/leido")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Marcar un mensaje como leído")
    public ResponseEntity<MensajeRespuesta> marcarLeido(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.marcarLeido(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar un mensaje")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
