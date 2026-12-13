package cl.ferreteria.order.servicio;

import cl.ferreteria.comun.errores.ExcepcionNegocio;
import cl.ferreteria.order.cliente.ClienteCatalogo;
import cl.ferreteria.order.cliente.ProductoDelCatalogo;
import cl.ferreteria.order.dto.BoletaRespuesta;
import cl.ferreteria.order.dto.ItemCompra;
import cl.ferreteria.order.dto.PeticionCompra;
import cl.ferreteria.order.dto.PeticionCupon;
import cl.ferreteria.order.dto.RespuestaCupon;
import cl.ferreteria.order.dto.RespuestaPago;
import cl.ferreteria.order.modelo.Boleta;
import cl.ferreteria.order.modelo.Cupon;
import cl.ferreteria.order.modelo.DetalleBoleta;
import cl.ferreteria.order.modelo.EstadoBoleta;
import cl.ferreteria.order.repositorio.RepositorioBoleta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * El pago simulado: la pieza central de order-service.
 *
 * Pasos de una compra:
 *  1. Se piden al catalogo los productos del carrito, con su PRECIO REAL.
 *  2. Se suma el subtotal con esos precios, no con los que mando el navegador.
 *  3. Se aplica el cupon si corresponde (no hay descuento sobre descuento).
 *  4. Se revisa el stock de cada producto.
 *  5. Se revisa la respuesta del banco (simulada).
 *  6. Si todo esta bien, se descuenta el stock y se emite la boleta.
 *
 * Si el stock falla a la mitad, se devuelve lo ya descontado. Ver mas abajo.
 */
@Service
public class ServicioCompra {

    private static final Logger log = LoggerFactory.getLogger(ServicioCompra.class);

    private final RepositorioBoleta repositorio;
    private final ClienteCatalogo catalogo;
    private final ServicioCupon servicioCupon;

    public ServicioCompra(RepositorioBoleta repositorio,
                          ClienteCatalogo catalogo,
                          ServicioCupon servicioCupon) {
        this.repositorio = repositorio;
        this.catalogo = catalogo;
        this.servicioCupon = servicioCupon;
    }

    /**
     * Intenta pagar el carrito.
     *
     * @param peticion  carrito y datos del cliente
     * @param usuarioId id del usuario si inicio sesion; null si compro de invitado
     */
    @Transactional
    public RespuestaPago pagar(PeticionCompra peticion, Long usuarioId) {

        // --- 1. Carrito sin repetidos -----------------------------------
        // Si el mismo producto viene dos veces, se juntan las cantidades.
        // Sin esto se podria pedir 3 y 3 de algo que tiene 5 de stock, y
        // cada revision por separado pasaria.
        Map<String, Integer> cantidades = agruparPorProducto(peticion.items());

        // --- 2. Precios REALES, consultados al catalogo -----------------
        Map<String, ProductoDelCatalogo> productos = new LinkedHashMap<>();
        for (String codigo : cantidades.keySet()) {
            productos.put(codigo, catalogo.buscarProducto(codigo));
        }

        // --- 3. Direccion: solo se exige cuando hay que despachar -------
        String direccion = armarDireccion(peticion);

        // --- 4. Subtotal con los precios del catalogo -------------------
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var entrada : cantidades.entrySet()) {
            ProductoDelCatalogo p = productos.get(entrada.getKey());
            subtotal = subtotal.add(
                    p.precioFinal().multiply(BigDecimal.valueOf(entrada.getValue())));
        }

        // --- 5. Cupon ---------------------------------------------------
        BigDecimal descuento = BigDecimal.ZERO;
        String cuponAplicado = "";

        Optional<Cupon> cupon = servicioCupon.buscar(peticion.cupon());
        if (cupon.isPresent()
                && servicioCupon.motivoSinCupon(List.copyOf(productos.values())).isEmpty()) {
            descuento = servicioCupon.calcularDescuento(subtotal, cupon.get().getPorcentaje());
            cuponAplicado = cupon.get().getCodigo();
        }

        BigDecimal total = subtotal.subtract(descuento);

        // --- 6. Motivos por los que la compra no procede ----------------
        // Se revisa el stock ANTES de cobrar: no tiene sentido aceptar un
        // pago por algo que no se puede despachar.
        for (var entrada : cantidades.entrySet()) {
            ProductoDelCatalogo p = productos.get(entrada.getKey());
            if (entrada.getValue() > p.stock()) {
                return RespuestaPago.fallo(
                        "No hay stock suficiente de \"" + p.nombre() + "\". "
                        + "Quedan " + p.stock() + " unidades.");
            }
        }

        if (!peticion.aprobado()) {
            return RespuestaPago.fallo("El medio de pago rechazó la transacción.");
        }

        // --- 7. Descontar el stock, producto por producto ---------------
        // Son llamadas a OTRO servicio, asi que @Transactional no las puede
        // deshacer: una vez que catalog-service descuenta, ya esta hecho.
        // Por eso se lleva una lista de lo descontado y, si uno falla, se
        // devuelve a mano lo anterior. Es la forma de no dejar stock perdido
        // cuando una compra se cae a la mitad.
        List<Map.Entry<String, Integer>> yaDescontados = new ArrayList<>();
        try {
            for (var entrada : cantidades.entrySet()) {
                catalogo.moverStock(entrada.getKey(), entrada.getValue());
                yaDescontados.add(entrada);
            }
        } catch (RuntimeException e) {
            log.warn("Falló el descuento de stock. Devolviendo {} productos ya descontados.",
                    yaDescontados.size());
            for (var hecho : yaDescontados) {
                catalogo.devolverStockSinFallar(hecho.getKey(), hecho.getValue());
            }
            return RespuestaPago.fallo(
                    "No se pudo completar la compra: " + e.getMessage());
        }

        // --- 8. Emitir la boleta ----------------------------------------
        Boleta boleta = new Boleta();
        boleta.setUsuarioId(usuarioId);
        boleta.setCorreo(peticion.correo().trim().toLowerCase());
        boleta.setNombre((peticion.nombre().trim() + " " + peticion.apellidos().trim()).trim());
        boleta.setEntrega(peticion.entrega());
        boleta.setDireccion(direccion);
        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setCupon(cuponAplicado);
        boleta.setTotal(total);
        boleta.setEstado(EstadoBoleta.PENDIENTE);

        for (var entrada : cantidades.entrySet()) {
            ProductoDelCatalogo p = productos.get(entrada.getKey());
            // Se guarda el nombre y el precio de HOY: la boleta no cambia
            // despues aunque el producto suba de precio.
            boleta.agregarDetalle(new DetalleBoleta(
                    p.id(), p.nombre(), p.precioFinal(), entrada.getValue()));
        }

        return RespuestaPago.ok(BoletaRespuesta.de(repositorio.save(boleta)));
    }

    /**
     * Revisa un cupon contra el carrito, sin comprar nada.
     * Es lo que llama el boton "Aplicar" del carrito.
     */
    @Transactional(readOnly = true)
    public RespuestaCupon revisarCupon(PeticionCupon peticion) {
        Map<String, Integer> cantidades = agruparPorProducto(peticion.items());

        List<ProductoDelCatalogo> productos = cantidades.keySet().stream()
                .map(catalogo::buscarProducto)
                .toList();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ProductoDelCatalogo p : productos) {
            subtotal = subtotal.add(
                    p.precioFinal().multiply(BigDecimal.valueOf(cantidades.get(p.id()))));
        }

        Optional<Cupon> cupon = servicioCupon.buscar(peticion.codigo());

        if (cupon.isEmpty()) {
            String motivo = (peticion.codigo() == null || peticion.codigo().isBlank())
                    ? "Ingrese un cupón."
                    : "Este cupón no existe.";
            return new RespuestaCupon(false, "", 0, motivo,
                    subtotal, BigDecimal.ZERO, subtotal);
        }

        String motivo = servicioCupon.motivoSinCupon(productos);
        if (!motivo.isEmpty()) {
            return new RespuestaCupon(false, cupon.get().getCodigo(),
                    cupon.get().getPorcentaje(), motivo,
                    subtotal, BigDecimal.ZERO, subtotal);
        }

        BigDecimal descuento =
                servicioCupon.calcularDescuento(subtotal, cupon.get().getPorcentaje());

        return new RespuestaCupon(true, cupon.get().getCodigo(),
                cupon.get().getPorcentaje(), "",
                subtotal, descuento, subtotal.subtract(descuento));
    }

    // ---------- Apoyo ----------

    /** Junta las cantidades cuando el mismo producto viene repetido. */
    private Map<String, Integer> agruparPorProducto(List<ItemCompra> items) {
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ItemCompra item : items) {
            String codigo = item.id().trim().toUpperCase();
            cantidades.merge(codigo, item.cantidad(), Integer::sum);
        }
        return cantidades;
    }

    /**
     * Arma la direccion de entrega.
     *
     * Si el cliente retira en tienda, la boleta va sin direccion. Si pide
     * despacho, la calle, la region y la comuna pasan a ser obligatorias:
     * la misma regla que validarCliente() en el frontend.
     */
    private String armarDireccion(PeticionCompra peticion) {
        if ("retiro".equals(peticion.entrega())) {
            return "";
        }

        if (vacio(peticion.calle()) || vacio(peticion.region()) || vacio(peticion.comuna())) {
            throw new ExcepcionNegocio(
                    "Para despacho a domicilio debe indicar calle, región y comuna.");
        }

        List<String> partes = new ArrayList<>();
        partes.add(peticion.calle().trim());
        if (!vacio(peticion.departamento())) {
            partes.add("Depto " + peticion.departamento().trim());
        }
        partes.add(peticion.comuna().trim());
        partes.add(peticion.region().trim());

        return String.join(", ", partes);
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
