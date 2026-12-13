package cl.ferreteria.order.controlador;

import cl.ferreteria.order.dto.PeticionCompra;
import cl.ferreteria.order.dto.PeticionCupon;
import cl.ferreteria.order.dto.RespuestaCupon;
import cl.ferreteria.order.dto.RespuestaPago;
import cl.ferreteria.order.servicio.ServicioCompra;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pago simulado y revision del cupon.
 *
 * Estos dos endpoints son publicos porque la tienda permite comprar sin tener
 * cuenta, igual que hoy en el frontend. Si el cliente SI inicio sesion, el
 * token viaja igual y la boleta queda enlazada a su usuario, lo que hace
 * posible el historial de compras.
 *
 * (Si mas adelante quieren obligar a tener cuenta para comprar, basta con
 *  sacar /api/v1/compras de las rutas publicas en application.properties.)
 */
@RestController
@RequestMapping("/api/v1/compras")
@Tag(name = "Compras", description = "Pago simulado y cupones de descuento")
public class ControladorCompra {

    private final ServicioCompra servicio;

    public ControladorCompra(ServicioCompra servicio) {
        this.servicio = servicio;
    }

    /**
     * Paga el carrito y emite la boleta.
     *
     * Siempre responde 200, incluso cuando la compra falla: el frontend lee
     * el campo "exitoso" para saber si mostrar la boleta o la pantalla de
     * pago rechazado. Un pago rechazado no es un error de la peticion, es un
     * resultado posible del negocio.
     */
    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Pagar el carrito",
               description = "Consulta los precios reales en el catálogo, aplica el "
                           + "cupón si corresponde, descuenta el stock y emite la "
                           + "boleta. El precio NO se recibe del carrito.")
    public ResponseEntity<RespuestaPago> pagar(
            @Valid @RequestBody PeticionCompra peticion,
            org.springframework.security.core.Authentication autenticacion) {

        // Si la compra viene con sesion iniciada, la boleta queda enlazada al
        // usuario. Ese id viaja dentro del propio token, puesto por
        // auth-service al iniciar sesion, asi que no hay que preguntarselo a
        // nadie. Si la compra es de invitado, queda en null.
        Long usuarioId = (autenticacion != null
                && autenticacion.getDetails() instanceof Long id) ? id : null;

        RespuestaPago respuesta = servicio.pagar(peticion, usuarioId);

        return ResponseEntity.status(respuesta.exitoso() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(respuesta);
    }

    /** Boton "Aplicar" del carrito: revisa el cupon sin comprar. */
    @PostMapping("/cupon")
    @SecurityRequirements
    @Operation(summary = "Revisar un cupón",
               description = "Devuelve el descuento que aplicaría, o el motivo "
                           + "por el que no se puede usar. La regla es que no hay "
                           + "descuento sobre descuento.")
    public ResponseEntity<RespuestaCupon> revisarCupon(
            @Valid @RequestBody PeticionCupon peticion) {

        return ResponseEntity.ok(servicio.revisarCupon(peticion));
    }
}
