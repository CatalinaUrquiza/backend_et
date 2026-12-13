package cl.ferreteria.comun.errores;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Atrapa los errores de los cuatro servicios y siempre responde con el mismo
 * formato (ver RespuestaError).
 *
 * Por que existe: sin esta clase, cuando algo falla Spring devuelve una pagina
 * de error con el rastro completo del programa. Eso confunde al frontend y, lo
 * peor, le muestra a cualquiera como esta hecho el sistema por dentro.
 *
 * @RestControllerAdvice significa "esto vale para TODOS los controladores",
 * asi que se escribe una vez en comun y los cuatro servicios lo heredan.
 */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    /**
     * Datos que no pasaron las validaciones de @Valid.
     * Devuelve 400 con la lista de campos malos, para que el formulario del
     * frontend pueda marcar cada uno.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaError> datosInvalidos(
            MethodArgumentNotValidException ex, HttpServletRequest peticion) {

        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Si un campo tiene dos errores, se queda con el primero.
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(
                RespuestaError.deCampos(400, "Hay campos con errores",
                        errores, peticion.getRequestURI()));
    }

    /** Regla del negocio que no se cumplio. El codigo HTTP viene en la excepcion. */
    @ExceptionHandler(ExcepcionNegocio.class)
    public ResponseEntity<RespuestaError> reglaDelNegocio(
            ExcepcionNegocio ex, HttpServletRequest peticion) {

        return ResponseEntity.status(ex.getEstado()).body(
                RespuestaError.de(ex.getEstado().value(), ex.getMessage(),
                        peticion.getRequestURI()));
    }

    /**
     * El usuario tiene token valido, pero su rol no alcanza para esta operacion.
     * Esto es 403 (prohibido), distinto de 401 (sin identificar).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RespuestaError> sinPermiso(HttpServletRequest peticion) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                RespuestaError.de(403, "No tiene permiso para esta operacion",
                        peticion.getRequestURI()));
    }

    /**
     * El cuerpo de la peticion no se pudo leer: JSON mal escrito, una fecha
     * con formato raro o un campo con el tipo equivocado.
     *
     * Esto es culpa de quien llama, no del servidor, asi que es 400 y no 500.
     * No se devuelve el detalle tecnico del error a proposito: ese mensaje
     * cuenta como se llaman las clases de Java por dentro.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaError> cuerpoIlegible(HttpServletRequest peticion) {
        return ResponseEntity.badRequest().body(
                RespuestaError.de(400,
                        "El cuerpo de la petición no se pudo leer. "
                        + "Revise que sea un JSON válido y codificado en UTF-8.",
                        peticion.getRequestURI()));
    }

    /**
     * Un dato de la URL no es del tipo esperado: por ejemplo /usuarios/abc
     * cuando el id tiene que ser un numero.
     *
     * Tambien es culpa de quien llama, asi que corresponde 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespuestaError> tipoEquivocado(
            MethodArgumentTypeMismatchException ex, HttpServletRequest peticion) {

        return ResponseEntity.badRequest().body(
                RespuestaError.de(400,
                        "El valor '" + ex.getValue() + "' no sirve para " + ex.getName(),
                        peticion.getRequestURI()));
    }

    /** Argumento invalido detectado en el codigo (por ejemplo, un id vacio). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RespuestaError> argumentoInvalido(
            IllegalArgumentException ex, HttpServletRequest peticion) {

        return ResponseEntity.badRequest().body(
                RespuestaError.de(400, ex.getMessage(), peticion.getRequestURI()));
    }

    /**
     * Cualquier otro error. Es la ultima red de seguridad.
     *
     * Los errores que Spring ya sabe clasificar (por ejemplo una ruta que no
     * existe, que es 404) implementan ErrorResponse y conservan su codigo. El
     * resto se considera falla interna: se registra completo en el log del
     * servidor, pero al cliente solo le llega un mensaje generico.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> errorInesperado(
            Exception ex, HttpServletRequest peticion) {

        if (ex instanceof ErrorResponse respuestaConocida) {
            HttpStatus estado = HttpStatus.valueOf(respuestaConocida.getStatusCode().value());
            return ResponseEntity.status(estado).body(
                    RespuestaError.de(estado.value(), ex.getMessage(),
                            peticion.getRequestURI()));
        }

        log.error("Error inesperado en {}", peticion.getRequestURI(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                RespuestaError.de(500, "Ocurrio un error en el servidor",
                        peticion.getRequestURI()));
    }
}
