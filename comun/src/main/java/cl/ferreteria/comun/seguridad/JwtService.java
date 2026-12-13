package cl.ferreteria.comun.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Crea y revisa los tokens JWT. Lo usan los cuatro servicios.
 *
 * Se emiten DOS tipos de token:
 *
 *  - Token de ACCESO: dura poco (1 hora por defecto) y es el que el frontend
 *    manda en cada peticion dentro del encabezado Authorization.
 *  - Token de REFRESCO: dura varios dias y sirve solo para pedir un token de
 *    acceso nuevo cuando el anterior vence, sin obligar al usuario a escribir
 *    su clave otra vez.
 *
 * Los dos se distinguen por el campo "tipo" que va dentro del token. Esto es
 * importante: un token de refresco NO sirve para entrar a los endpoints, asi
 * que aunque alguien lo robe no puede usarlo directamente para pedir datos.
 *
 * El token guarda el correo del usuario y su rol, por lo que para saber quien
 * viene no hace falta consultar la base de datos en cada peticion.
 */
@Service
public class JwtService {

    /** Nombre del campo que distingue un token de acceso de uno de refresco. */
    private static final String CAMPO_TIPO = "tipo";

    /** Nombre del campo donde viaja el rol del usuario. */
    private static final String CAMPO_ROL = "rol";

    /**
     * Id del usuario en la base.
     *
     * Va dentro del token para que los otros servicios sepan QUIEN compro sin
     * tener que preguntarle a auth-service en cada peticion. Asi order-service
     * puede enlazar la boleta con su usuario (la relacion USUARIO -> BOLETA
     * del modelo) usando solo el token.
     *
     * Las cuentas de sistema, como la que usa order-service para hablar con
     * catalog-service, no tienen id: ahi el campo simplemente no viaja.
     */
    private static final String CAMPO_ID = "uid";

    private static final String TIPO_ACCESO = "acceso";
    private static final String TIPO_REFRESCO = "refresco";

    private final SecretKey clave;
    private final long minutosAcceso;
    private final long diasRefresco;

    /**
     * La clave trae un valor por defecto para que el proyecto arranque en
     * cualquier computador recien descargado. En un sistema real se entrega
     * por variable de ambiente (JWT_SECRET) y nunca se sube al repositorio.
     */
    public JwtService(
            @Value("${jwt.secret:ferreteria-los-maestros-clave-para-firmar-los-tokens-jwt-2026}") String secreto,
            @Value("${jwt.minutos-acceso:60}") long minutosAcceso,
            @Value("${jwt.dias-refresco:7}") long diasRefresco) {

        // HS256 exige una clave de al menos 32 caracteres (256 bits).
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "La propiedad jwt.secret debe tener al menos 32 caracteres.");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutosAcceso = minutosAcceso;
        this.diasRefresco = diasRefresco;
    }

    /** Token corto que el frontend manda en cada peticion. */
    public String generarAcceso(String correo, String rol, Long usuarioId) {
        return generar(correo, rol, usuarioId, TIPO_ACCESO, minutosAcceso * 60);
    }

    /** Igual que el anterior, para cuentas de sistema que no tienen id. */
    public String generarAcceso(String correo, String rol) {
        return generarAcceso(correo, rol, null);
    }

    /** Token largo que solo sirve para pedir un token de acceso nuevo. */
    public String generarRefresco(String correo, String rol, Long usuarioId) {
        return generar(correo, rol, usuarioId, TIPO_REFRESCO, diasRefresco * 24 * 60 * 60);
    }

    public String generarRefresco(String correo, String rol) {
        return generarRefresco(correo, rol, null);
    }

    /** Arma el token y lo firma con la clave secreta. */
    private String generar(String correo, String rol, Long usuarioId,
                           String tipo, long segundosDuracion) {
        Instant ahora = Instant.now();

        var constructor = Jwts.builder()
                .subject(correo)
                .claim(CAMPO_ROL, rol)
                .claim(CAMPO_TIPO, tipo);

        if (usuarioId != null) {
            constructor.claim(CAMPO_ID, usuarioId);
        }

        return constructor
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusSeconds(segundosDuracion)))
                .signWith(clave)
                .compact();
    }

    /**
     * Abre el token y devuelve su contenido.
     * Lanza JwtException si la firma no calza o si ya vencio.
     */
    public Claims leerContenido(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** true si el token esta bien firmado y todavia no vence. */
    public boolean esValido(String token) {
        try {
            leerContenido(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Correo del usuario dueno del token. */
    public String obtenerCorreo(String token) {
        return leerContenido(token).getSubject();
    }

    /** Rol guardado dentro del token (ADMIN, VENDEDOR o CLIENTE). */
    public String obtenerRol(String token) {
        return leerContenido(token).get(CAMPO_ROL, String.class);
    }

    /**
     * Id del usuario guardado en el token, o null si no trae ninguno
     * (cuentas de sistema, o tokens emitidos antes de agregar este campo).
     */
    public Long obtenerUsuarioId(String token) {
        Number id = leerContenido(token).get(CAMPO_ID, Number.class);
        return id == null ? null : id.longValue();
    }

    /** true si el token es de acceso (el que sirve para entrar a los endpoints). */
    public boolean esDeAcceso(String token) {
        return TIPO_ACCESO.equals(leerContenido(token).get(CAMPO_TIPO, String.class));
    }

    /** true si el token es de refresco (el que sirve para renovar). */
    public boolean esDeRefresco(String token) {
        return TIPO_REFRESCO.equals(leerContenido(token).get(CAMPO_TIPO, String.class));
    }

    /** Cuantos segundos dura el token de acceso, para informarlo al frontend. */
    public long segundosDeAcceso() {
        return minutosAcceso * 60;
    }
}
