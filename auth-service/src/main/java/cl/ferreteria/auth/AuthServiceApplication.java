package cl.ferreteria.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de usuarios: registro, login, roles y tokens JWT.
 * Escucha en el puerto 8081.
 *
 * scanBasePackages incluye "cl.ferreteria.comun" para que este servicio
 * tambien tome la configuracion de seguridad y de Swagger de la libreria
 * compartida, que vive en otro paquete.
 */
@SpringBootApplication(scanBasePackages = {"cl.ferreteria.auth", "cl.ferreteria.comun"})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
