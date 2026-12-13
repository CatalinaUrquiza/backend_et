package cl.ferreteria.contact;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de contacto: mensajes del formulario.
 * Escucha en el puerto 8084.
 *
 * scanBasePackages incluye "cl.ferreteria.comun" para que este servicio
 * tambien tome la configuracion de seguridad y de Swagger de la libreria
 * compartida, que vive en otro paquete.
 */
@SpringBootApplication(scanBasePackages = {"cl.ferreteria.contact", "cl.ferreteria.comun"})
public class ContactServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContactServiceApplication.class, args);
    }
}
