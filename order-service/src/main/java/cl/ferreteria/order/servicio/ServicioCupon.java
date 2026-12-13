package cl.ferreteria.order.servicio;

import cl.ferreteria.order.cliente.ProductoDelCatalogo;
import cl.ferreteria.order.modelo.Cupon;
import cl.ferreteria.order.repositorio.RepositorioCupon;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Reglas del cupon de descuento.
 *
 * La regla de la tienda es "no hay descuento sobre descuento": si algun
 * producto del carrito ya viene rebajado, el cupon no se aplica. Es la misma
 * regla que hoy vive en motivoSinCupon() dentro de src/utils/carrito.js.
 *
 * Esta clase es la unica que sabe calcular descuentos, asi el carrito y el
 * pago nunca pueden dar resultados distintos.
 */
@Service
public class ServicioCupon {

    private final RepositorioCupon repositorio;

    public ServicioCupon(RepositorioCupon repositorio) {
        this.repositorio = repositorio;
    }

    /** Busca un cupon vigente. Ignora mayusculas y espacios, igual que el frontend. */
    @Transactional(readOnly = true)
    public Optional<Cupon> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return repositorio.findByCodigoAndActivoTrue(codigo.trim().toUpperCase());
    }

    /**
     * Explica por que el cupon NO se puede usar con este carrito.
     * Devuelve texto vacio cuando si se puede.
     */
    public String motivoSinCupon(List<ProductoDelCatalogo> productos) {
        if (productos.isEmpty()) {
            return "Añada productos antes de usar un cupón.";
        }

        List<String> enOferta = productos.stream()
                .filter(ProductoDelCatalogo::enOferta)
                .map(ProductoDelCatalogo::nombre)
                .toList();

        if (!enOferta.isEmpty()) {
            return "El cupón no se puede usar junto con productos en oferta: "
                    + String.join(", ", enOferta) + ".";
        }

        return "";
    }

    /**
     * Calcula cuanto descuenta el cupon sobre un subtotal.
     *
     * Se redondea al peso entero, porque en Chile no existen los centavos.
     * HALF_UP es el redondeo de toda la vida: 0.5 sube. Da el mismo resultado
     * que Math.round() del frontend, para que la tienda y el servidor nunca
     * muestren cifras distintas.
     */
    public BigDecimal calcularDescuento(BigDecimal subtotal, int porcentaje) {
        return subtotal
                .multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .setScale(0, RoundingMode.HALF_UP);
    }
}
