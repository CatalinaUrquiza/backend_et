package cl.ferreteria.order.controlador;

import cl.ferreteria.order.dto.BoletaRespuesta;
import cl.ferreteria.order.dto.PeticionEstado;
import cl.ferreteria.order.servicio.ServicioBoleta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Consulta de boletas y reportes.
 *
 * Permisos segun la pauta:
 *  - Ver todas las boletas: ADMIN y VENDEDOR ("puede visualizar la lista de
 *    órdenes y el detalle").
 *  - Cambiar el estado y ver reportes: solo ADMIN.
 *  - Ver sus propias compras: cualquier usuario con sesion iniciada.
 */
@RestController
@RequestMapping("/api/v1/boletas")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Boletas", description = "Órdenes de compra, estados y reportes")
public class ControladorBoleta {

    private final ServicioBoleta servicio;

    public ControladorBoleta(ServicioBoleta servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Listar boletas",
               description = "Todas las órdenes, la más reciente primero. "
                           + "Se puede filtrar por estado.")
    public ResponseEntity<List<BoletaRespuesta>> listar(
            @RequestParam(required = false) String estado) {

        return ResponseEntity.ok(
                estado == null || estado.isBlank()
                        ? servicio.listar()
                        : servicio.porEstado(estado));
    }

    /**
     * Historial del propio usuario.
     *
     * Va ANTES de /{numero} en el archivo por claridad, pero Spring no se
     * confunde: "mias" no calza con el tipo Long de {numero}.
     */
    @GetMapping("/mias")
    @Operation(summary = "Mis compras",
               description = "Historial del usuario que viene en el token.")
    public ResponseEntity<List<BoletaRespuesta>> misCompras(
            @AuthenticationPrincipal String correo) {

        return ResponseEntity.ok(servicio.porCorreo(correo));
    }

    @GetMapping("/cliente/{correo}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Compras de un cliente",
               description = "Historial de compras de un usuario, para el panel.")
    public ResponseEntity<List<BoletaRespuesta>> porCliente(@PathVariable String correo) {
        return ResponseEntity.ok(servicio.porCorreo(correo));
    }

    @GetMapping("/reportes")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reportes de venta",
               description = "Total vendido, cantidad de compras, boletas por "
                           + "estado y los diez productos más vendidos.")
    public ResponseEntity<Map<String, Object>> reportes() {
        return ResponseEntity.ok(servicio.reportes());
    }

    /**
     * Ver una boleta.
     *
     * ADMIN y VENDEDOR ven cualquiera. Un cliente solo ve las suyas: por eso
     * aqui no hay @PreAuthorize y la revision se hace adentro, donde se puede
     * comparar el correo del token con el de la boleta.
     */
    @GetMapping("/{numero}")
    @Operation(summary = "Ver una boleta",
               description = "El administrador y el vendedor ven cualquiera. "
                           + "Un cliente solo puede ver las suyas.")
    public ResponseEntity<BoletaRespuesta> buscar(
            @PathVariable Long numero,
            @AuthenticationPrincipal String correo,
            org.springframework.security.core.Authentication autenticacion) {

        boolean esDelPanel = autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                            || a.getAuthority().equals("ROLE_VENDEDOR"));

        return ResponseEntity.ok(esDelPanel
                ? servicio.buscar(numero)
                : servicio.buscarComoDuenio(numero, correo));
    }

    @PatchMapping("/{numero}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar el estado de una boleta",
               description = "Al cancelar, el stock se devuelve al inventario.")
    public ResponseEntity<BoletaRespuesta> cambiarEstado(
            @PathVariable Long numero,
            @Valid @RequestBody PeticionEstado peticion) {

        return ResponseEntity.ok(servicio.cambiarEstado(numero, peticion.estado()));
    }
}
