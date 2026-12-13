package cl.ferreteria.comun.seguridad;

import cl.ferreteria.comun.errores.RespuestaError;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Seguridad compartida por los cuatro servicios.
 *
 * En la entrega anterior cada servicio tenia su propia copia de esta
 * configuracion, y con el tiempo quedaron distintas entre si. Aqui se escribe
 * UNA vez: si manana cambia una regla, cambia para los cuatro.
 *
 * Reglas que deja puestas:
 *  - Sin sesiones: cada peticion se identifica sola con su token (STATELESS).
 *  - Sin CSRF: no hay formularios con sesion, el token ya protege.
 *  - CORS abierto solo para las direcciones del frontend.
 *  - Swagger siempre visible, para que el profesor pueda revisar la API.
 *  - Falta token  -> 401 (no identificado)
 *    Rol insuficiente -> 403 (identificado, pero sin permiso)
 *  - El resto de los permisos se declara con @PreAuthorize en cada controlador.
 *
 * Cada servicio dice cuales de SUS rutas son publicas desde su
 * application.properties, sin tocar esta clase:
 *
 *   seguridad.rutas-publicas=/api/v1/auth/**
 *   seguridad.rutas-publicas-get=/api/v1/productos/**
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // habilita @PreAuthorize en los controladores
public class SeguridadBase {

    /** Direcciones de Swagger: siempre abiertas, en todos los servicios. */
    private static final String[] RUTAS_SWAGGER = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs",
            "/v3/api-docs/**"
    };

    private final String[] rutasPublicas;
    private final String[] rutasPublicasGet;
    private final String[] rutasPublicasPost;
    private final List<String> origenesPermitidos;

    public SeguridadBase(
            @Value("${seguridad.rutas-publicas:}") String[] rutasPublicas,
            @Value("${seguridad.rutas-publicas-get:}") String[] rutasPublicasGet,
            @Value("${seguridad.rutas-publicas-post:}") String[] rutasPublicasPost,
            @Value("${cors.origenes:http://localhost:5173,http://localhost:5174}") String[] origenes) {

        this.rutasPublicas = limpiar(rutasPublicas);
        this.rutasPublicasGet = limpiar(rutasPublicasGet);
        this.rutasPublicasPost = limpiar(rutasPublicasPost);
        this.origenesPermitidos = Arrays.asList(limpiar(origenes));
    }

    /** Quita los textos vacios que deja una propiedad sin valor. */
    private static String[] limpiar(String[] valores) {
        if (valores == null) {
            return new String[0];
        }
        return Arrays.stream(valores)
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .toArray(String[]::new);
    }

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 FiltroJwt filtroJwt,
                                                 ObjectMapper mapper) throws Exception {
        http
            // La API no usa formularios con sesion, asi que CSRF no aplica.
            .csrf(csrf -> csrf.disable())

            // Permisos de origen para que el frontend (otro puerto) pueda llamar.
            .cors(cors -> cors.configurationSource(origenesDelFrontend()))

            // Nada se guarda entre peticiones: el token es la identidad.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(rutas -> {
                // Swagger abierto.
                rutas.requestMatchers(RUTAS_SWAGGER).permitAll();

                // El navegador manda un OPTIONS antes de cada llamada con token.
                rutas.requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll();

                // Rutas publicas que declaro este servicio.
                if (rutasPublicas.length > 0) {
                    rutas.requestMatchers(rutasPublicas).permitAll();
                }
                if (rutasPublicasGet.length > 0) {
                    rutas.requestMatchers(org.springframework.http.HttpMethod.GET, rutasPublicasGet).permitAll();
                }
                if (rutasPublicasPost.length > 0) {
                    rutas.requestMatchers(org.springframework.http.HttpMethod.POST, rutasPublicasPost).permitAll();
                }

                // Todo lo demas exige token valido.
                rutas.anyRequest().authenticated();
            })

            // Respuestas claras cuando falta token o sobra atrevimiento.
            .exceptionHandling(errores -> errores
                    .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler(manejadorSinPermiso(mapper)))

            // Nuestro filtro corre antes del de usuario y clave de Spring.
            .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Responde 403 en JSON cuando el usuario esta identificado pero su rol no
     * alcanza. Sin esto Spring devuelve una pagina HTML que el frontend no
     * sabe leer.
     */
    private AccessDeniedHandler manejadorSinPermiso(ObjectMapper mapper) {
        return (peticion, respuesta, excepcion) -> {
            respuesta.setStatus(HttpStatus.FORBIDDEN.value());
            respuesta.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            respuesta.setCharacterEncoding("UTF-8");
            mapper.writeValue(respuesta.getWriter(),
                    RespuestaError.de(403, "No tiene permiso para esta operacion",
                            peticion.getRequestURI()));
        };
    }

    /**
     * CORS: el navegador bloquea las llamadas entre puertos distintos salvo que
     * el servidor diga que si. El frontend corre en 5173 y 5174.
     */
    @Bean
    public CorsConfigurationSource origenesDelFrontend() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origenesPermitidos);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", config);
        return fuente;
    }

    /**
     * BCrypt para guardar las claves. Nunca se guarda la clave tal como el
     * usuario la escribio: se guarda su huella, que no se puede devolver.
     */
    @Bean
    public PasswordEncoder codificadorDeClaves() {
        return new BCryptPasswordEncoder();
    }
}
