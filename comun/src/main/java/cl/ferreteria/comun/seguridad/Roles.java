package cl.ferreteria.comun.seguridad;

/**
 * Los tres roles del sistema, escritos en un solo lugar.
 *
 * Spring Security espera que las autoridades empiecen con "ROLE_", pero dentro
 * del token JWT guardamos el nombre limpio (ADMIN, VENDEDOR, CLIENTE). Por eso
 * hay dos grupos de constantes: el nombre que viaja en el token y la autoridad
 * que entiende Spring.
 *
 * Equivalencia con los nombres que usa el frontend:
 *   Administrador -> ADMIN
 *   Vendedor      -> VENDEDOR
 *   Cliente       -> CLIENTE
 */
public final class Roles {

    /** Acceso total al sistema. */
    public static final String ADMIN = "ADMIN";

    /** Solo puede ver la lista y el detalle de productos y de ordenes. */
    public static final String VENDEDOR = "VENDEDOR";

    /** Solo puede usar la tienda. */
    public static final String CLIENTE = "CLIENTE";

    /** Prefijo que Spring Security le pone a cada rol. */
    public static final String PREFIJO = "ROLE_";

    private Roles() {
        // Clase de solo constantes: no se crean objetos de ella.
    }

    /**
     * Convierte el rol del token en la autoridad que entiende Spring Security.
     * Ejemplo: "ADMIN" -> "ROLE_ADMIN"
     */
    public static String autoridad(String rol) {
        return PREFIJO + rol;
    }

    /** Revisa que el texto recibido sea uno de los tres roles validos. */
    public static boolean esValido(String rol) {
        return ADMIN.equals(rol) || VENDEDOR.equals(rol) || CLIENTE.equals(rol);
    }
}
