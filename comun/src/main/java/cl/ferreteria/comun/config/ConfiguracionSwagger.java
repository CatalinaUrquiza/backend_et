package cl.ferreteria.comun.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de Swagger, compartida por los cuatro servicios.
 *
 * Swagger arma solo la pagina de documentacion leyendo los controladores. Lo
 * que agrega esta clase es el esquema "bearerAuth", que es lo que hace
 * aparecer el boton Authorize arriba a la derecha.
 *
 * Como se usa en la demostracion:
 *  1. POST /api/v1/auth/login  ->  copiar el token de la respuesta
 *  2. Apretar Authorize y pegarlo (sin escribir "Bearer", Swagger lo agrega)
 *  3. Probar cualquier endpoint protegido
 *
 * En la entrega anterior faltaba este boton, asi que los endpoints con token
 * no se podian probar desde Swagger y siempre respondian 401.
 *
 * Cada servicio pone su nombre en su application.properties
 * (spring.application.name), por eso el titulo sale distinto en cada puerto.
 */
@Configuration
public class ConfiguracionSwagger {

    /** Nombre interno del esquema de seguridad. */
    private static final String ESQUEMA = "bearerAuth";

    private final String nombreDelServicio;

    public ConfiguracionSwagger(
            @Value("${spring.application.name:servicio}") String nombreDelServicio) {
        this.nombreDelServicio = nombreDelServicio;
    }

    @Bean
    public OpenAPI documentacionDeLaApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API " + nombreDelServicio + " - Ferreteria Los Maestros")
                        .version("1.0.0")
                        .description("""
                                Backend de la tienda Ferreteria Los Maestros (DSY1104).

                                Para probar los endpoints protegidos:
                                1. Pedir un token en POST /api/v1/auth/login
                                2. Apretar el boton Authorize y pegar el token
                                3. Llamar al endpoint que se quiera revisar
                                """)
                        .contact(new Contact().name("Catalina Urquiza y Felipe Rosales")))

                // Declara que la API usa tokens JWT en el encabezado Authorization.
                .components(new Components().addSecuritySchemes(ESQUEMA,
                        new SecurityScheme()
                                .name(ESQUEMA)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token entregado por el login")))

                // Hace que el token se mande por defecto en todos los endpoints.
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
