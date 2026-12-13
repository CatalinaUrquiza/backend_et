package cl.ferreteria.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de ordenes: boletas, detalle, cupon y pago.
 * Escucha en el puerto 8083.
 *
 * scanBasePackages incluye "cl.ferreteria.comun" para que este servicio
 * tambien tome la configuracion de seguridad y de Swagger de la libreria
 * compartida, que vive en otro paquete.
 */
@SpringBootApplication(scanBasePackages = {"cl.ferreteria.order", "cl.ferreteria.comun"})
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
