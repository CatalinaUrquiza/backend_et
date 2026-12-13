package cl.ferreteria.order.cliente;

import cl.ferreteria.comun.errores.ExcepcionNegocio;
import cl.ferreteria.comun.seguridad.JwtService;
import cl.ferreteria.comun.seguridad.Roles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Habla con catalog-service por REST.
 *
 * Esta clase es la "integracion entre servicios" que pide la pauta: dos
 * aplicaciones distintas, en puertos distintos, que se comunican por HTTP.
 *
 * Como se identifica un servicio ante otro:
 * El endpoint que mueve el stock exige rol ADMIN, pero quien compra suele ser
 * un CLIENTE. La solucion es que order-service se presente con un token
 * propio, firmado con la MISMA clave secreta que comparten los servicios. Es
 * una cuenta de sistema, no una persona: por eso el correo es
 * "order-service@sistema".
 */
@Component
public class ClienteCatalogo {

    private static final Logger log = LoggerFactory.getLogger(ClienteCatalogo.class);

    /** Identidad con la que este servicio se presenta ante el otro. */
    private static final String CUENTA_DE_SISTEMA = "order-service@sistema";

    private final RestClient http;
    private final JwtService jwtService;

    /**
     * El RestClient se crea aqui mismo, apuntando al catalogo.
     *
     * La direccion no esta escrita en el codigo: viene de
     * servicios.catalogo.url en application.properties, asi que si manana el
     * catalogo cambia de puerto o de servidor basta editar esa linea.
     */
    public ClienteCatalogo(JwtService jwtService,
                           @Value("${servicios.catalogo.url:http://localhost:8082}") String urlCatalogo) {

        this.http = RestClient.create(urlCatalogo);
        this.jwtService = jwtService;
    }

    /**
     * Pide un producto al catalogo.
     *
     * Esto es lo que impide que alguien se invente el precio: el carrito solo
     * manda el codigo y la cantidad, y el precio real se consulta aqui. Si se
     * confiara en el precio que llega del navegador, cualquiera podria
     * comprar un saco de cemento en $1 editando la peticion.
     */
    public ProductoDelCatalogo buscarProducto(String codigo) {
        try {
            ProductoDelCatalogo producto = http.get()
                    .uri("/api/v1/productos/{codigo}", codigo)
                    .retrieve()
                    .body(ProductoDelCatalogo.class);

            if (producto == null) {
                throw new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe el producto " + codigo);
            }
            return producto;

        } catch (RestClientException e) {
            throw problemaDeConexion(e, codigo, "consultar el producto");
        }
    }

    /**
     * Descuenta stock. Con cantidad negativa lo devuelve al inventario.
     *
     * @param codigo   producto a mover
     * @param cantidad positiva descuenta, negativa devuelve
     */
    public void moverStock(String codigo, int cantidad) {
        try {
            http.patch()
                    .uri("/api/v1/productos/{codigo}/stock", codigo)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDeSistema())
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException e) {
            throw problemaDeConexion(e, codigo, "mover el stock");
        }
    }

    /**
     * Devuelve stock sin lanzar error si falla.
     *
     * Se usa para deshacer: si una compra se cae a la mitad, hay que devolver
     * lo que ya se alcanzo a descontar. Si ESE intento tambien falla, no sirve
     * de nada lanzar otra excepcion encima del error original, asi que solo se
     * deja anotado en el log para poder revisarlo despues.
     */
    public void devolverStockSinFallar(String codigo, int cantidad) {
        try {
            moverStock(codigo, -cantidad);
        } catch (Exception e) {
            log.error("No se pudo devolver el stock de {} ({} unidades). "
                    + "Hay que corregirlo a mano.", codigo, cantidad, e);
        }
    }

    /**
     * Arma un token para que catalog-service acepte la llamada.
     *
     * Se genera uno nuevo en cada operacion en vez de guardarlo: asi nunca
     * hay un token de administrador dando vueltas en memoria mas tiempo del
     * necesario.
     */
    private String tokenDeSistema() {
        return jwtService.generarAcceso(CUENTA_DE_SISTEMA, Roles.ADMIN);
    }

    /**
     * Traduce una falla de la llamada al catalogo en un error nuestro.
     *
     * Se distinguen dos situaciones muy distintas:
     *
     * 1. El catalogo SI contesto, pero con un error (404, 400). Eso no es una
     *    falla de comunicacion, es una respuesta: se reenvia como error de
     *    negocio para que el cliente vea el motivo real.
     *
     * 2. El catalogo NO contesto (apagado, puerto cambiado, red caida). Ahi
     *    se responde 503, que significa "el servicio no esta disponible", y
     *    se deja el detalle en el log para poder revisarlo.
     *
     * Se mira el codigo de estado de la respuesta, no el texto del mensaje.
     * Buscar "404" dentro del texto seria fragil: un producto que se llamara
     * justamente "404" daria un falso positivo.
     */
    private ExcepcionNegocio problemaDeConexion(RestClientException e,
                                                String codigo, String accion) {

        if (e instanceof HttpStatusCodeException respuesta) {
            HttpStatus estado = HttpStatus.valueOf(respuesta.getStatusCode().value());

            if (estado == HttpStatus.NOT_FOUND) {
                return new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe el producto " + codigo + ".");
            }
            if (estado == HttpStatus.BAD_REQUEST) {
                return new ExcepcionNegocio(HttpStatus.BAD_REQUEST,
                        "El catálogo rechazó " + accion + " de " + codigo
                        + ". Puede ser falta de stock.");
            }

            log.error("catalog-service respondió {} al {} de {}",
                    estado, accion, codigo, e);
        } else {
            log.error("Falló la comunicación con catalog-service al {} de {}",
                    accion, codigo, e);
        }

        return new ExcepcionNegocio(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo contactar al servicio de catálogo. "
                + "Revise que esté encendido en el puerto 8082.");
    }
}
