package cl.ferreteria.comun.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Revisa el token en CADA peticion que llega, antes de que pase al controlador.
 *
 * Pasos:
 *  1. Busca el encabezado "Authorization: Bearer <token>".
 *  2. Si no viene, deja pasar la peticion sin usuario. Si la ruta era privada,
 *     mas adelante Spring Security responde 401.
 *  3. Si viene, revisa la firma y la fecha de vencimiento.
 *  4. Acepta SOLO tokens de acceso: un token de refresco no abre endpoints.
 *  5. Guarda el correo y el rol en el contexto de seguridad.
 *
 * El rol se saca del propio token, NO de la base de datos. Asi cada peticion se
 * resuelve sin una consulta extra y los servicios no necesitan la tabla de
 * usuarios para saber quien esta entrando.
 */
@Component
public class FiltroJwt extends OncePerRequestFilter {

    private static final String ENCABEZADO = "Authorization";
    private static final String PREFIJO_BEARER = "Bearer ";

    private final JwtService jwtService;

    public FiltroJwt(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest peticion,
            @NonNull HttpServletResponse respuesta,
            @NonNull FilterChain cadena) throws ServletException, IOException {

        String token = extraerToken(peticion);

        // Solo intentamos autenticar si viene un token y nadie lo hizo antes.
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            autenticarSiCorresponde(token, peticion);
        }

        cadena.doFilter(peticion, respuesta);
    }

    /** Saca el token del encabezado "Authorization: Bearer <token>". */
    private String extraerToken(HttpServletRequest peticion) {
        String encabezado = peticion.getHeader(ENCABEZADO);
        if (encabezado != null && encabezado.startsWith(PREFIJO_BEARER)) {
            String token = encabezado.substring(PREFIJO_BEARER.length()).trim();
            return token.isEmpty() ? null : token;
        }
        return null;
    }

    /**
     * Si el token sirve, deja al usuario autenticado para esta peticion.
     * Si no sirve, no hace nada: la peticion sigue como anonima y Spring
     * Security decide despues si la ruta necesitaba token.
     */
    private void autenticarSiCorresponde(String token, HttpServletRequest peticion) {
        try {
            // Un token de refresco no puede usarse para entrar a los endpoints.
            if (!jwtService.esDeAcceso(token)) {
                return;
            }

            String correo = jwtService.obtenerCorreo(token);
            String rol = jwtService.obtenerRol(token);

            if (correo == null || rol == null || !Roles.esValido(rol)) {
                return;
            }

            var autenticacion = new UsernamePasswordAuthenticationToken(
                    correo,
                    null,
                    List.of(new SimpleGrantedAuthority(Roles.autoridad(rol))));

            // El id del usuario queda guardado aparte, para los servicios que
            // necesitan enlazar un registro con su dueno (por ejemplo, una
            // boleta con el usuario que la compro).
            autenticacion.setDetails(jwtService.obtenerUsuarioId(token));

            SecurityContextHolder.getContext().setAuthentication(autenticacion);

        } catch (Exception e) {
            // Token mal firmado, vencido o alterado: se ignora a proposito.
            // Limpiamos por si quedo algo a medio escribir en el contexto.
            SecurityContextHolder.clearContext();
            logger.debug("Token JWT rechazado: " + e.getMessage());
        }
    }

    /**
     * Spring Security no debe guardar la sesion en memoria: cada peticion trae
     * su propio token. Esto evita que se cree una sesion HTTP por usuario.
     */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }
}
