package cl.ferreteria.auth.controlador;

import cl.ferreteria.auth.dto.PeticionCambiarClave;
import cl.ferreteria.auth.dto.PeticionLogin;
import cl.ferreteria.auth.dto.PeticionPerfil;
import cl.ferreteria.auth.dto.PeticionRefresco;
import cl.ferreteria.auth.dto.PeticionRegistro;
import cl.ferreteria.auth.dto.RespuestaAutenticacion;
import cl.ferreteria.auth.dto.UsuarioRespuesta;
import cl.ferreteria.auth.servicio.ServicioAutenticacion;
import cl.ferreteria.auth.servicio.ServicioUsuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de cuenta: registrarse, entrar, renovar el token y ver o editar
 * el perfil propio.
 *
 * La ruta lleva /v1 porque la pauta pide versionar la API. Si manana cambia la
 * forma de alguna respuesta, se publica /api/v2/... y las dos conviven: las
 * aplicaciones viejas siguen funcionando mientras se actualizan.
 *
 * El controlador no tiene logica: recibe, llama al servicio y responde.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y perfil propio")
public class ControladorAutenticacion {

    private final ServicioAutenticacion servicioAutenticacion;
    private final ServicioUsuario servicioUsuario;

    public ControladorAutenticacion(ServicioAutenticacion servicioAutenticacion,
                                    ServicioUsuario servicioUsuario) {
        this.servicioAutenticacion = servicioAutenticacion;
        this.servicioUsuario = servicioUsuario;
    }

    /** Crear cuenta desde la tienda. Queda siempre con rol CLIENTE. */
    @PostMapping("/registro")
    @SecurityRequirements  // publico: no pide token
    @Operation(summary = "Registrar un cliente nuevo",
               description = "Crea la cuenta y devuelve los tokens, "
                           + "para que quede con la sesión iniciada.")
    public ResponseEntity<RespuestaAutenticacion> registro(
            @Valid @RequestBody PeticionRegistro peticion) {

        RespuestaAutenticacion respuesta = servicioAutenticacion.registrar(peticion);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    /** Iniciar sesion. Devuelve token de acceso y token de refresco. */
    @PostMapping("/login")
    @SecurityRequirements  // publico: no pide token
    @Operation(summary = "Iniciar sesión",
               description = "Devuelve el token de acceso, el de refresco "
                           + "y los datos del usuario.")
    public ResponseEntity<RespuestaAutenticacion> login(
            @Valid @RequestBody PeticionLogin peticion) {

        return ResponseEntity.ok(servicioAutenticacion.iniciarSesion(peticion));
    }

    /**
     * Renovar el token de acceso usando el de refresco.
     * Es lo que permite que la sesion siga abierta sin volver a pedir la clave.
     */
    @PostMapping("/refrescar")
    @SecurityRequirements  // publico: la credencial es el propio token de refresco
    @Operation(summary = "Renovar el token de acceso",
               description = "Recibe el token de refresco y entrega un token "
                           + "de acceso nuevo. Un token de acceso no sirve aquí.")
    public ResponseEntity<RespuestaAutenticacion> refrescar(
            @Valid @RequestBody PeticionRefresco peticion) {

        return ResponseEntity.ok(servicioAutenticacion.renovar(peticion.refresco()));
    }

    /**
     * Datos del usuario que viene en el token.
     *
     * El frontend lo llama al cargar la pagina: si el token sigue sirviendo,
     * recupera la sesion sin pedir la clave de nuevo. Eso es lo que la pauta
     * pide cuando dice que la sesion debe mantenerse aunque se recargue.
     */
    @GetMapping("/yo")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Ver mi perfil",
               description = "Devuelve los datos del usuario dueño del token.")
    public ResponseEntity<UsuarioRespuesta> miPerfil(
            @AuthenticationPrincipal String correo) {

        return ResponseEntity.ok(servicioAutenticacion.buscarPorCorreo(correo));
    }

    /** Editar el perfil propio. No permite cambiar correo, RUN ni rol. */
    @PutMapping("/yo")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar mi perfil",
               description = "Cambia los datos personales. El correo, el RUN "
                           + "y el rol no se pueden editar aquí.")
    public ResponseEntity<UsuarioRespuesta> editarMiPerfil(
            @AuthenticationPrincipal String correo,
            @Valid @RequestBody PeticionPerfil peticion) {

        return ResponseEntity.ok(servicioUsuario.editarPerfil(correo, peticion));
    }

    /** Cambiar la clave propia. Pide la clave actual. */
    @PutMapping("/yo/clave")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar mi clave",
               description = "Exige la clave actual antes de aceptar la nueva.")
    public ResponseEntity<Void> cambiarMiClave(
            @AuthenticationPrincipal String correo,
            @Valid @RequestBody PeticionCambiarClave peticion) {

        servicioUsuario.cambiarClave(correo, peticion);
        return ResponseEntity.noContent().build();
    }
}
