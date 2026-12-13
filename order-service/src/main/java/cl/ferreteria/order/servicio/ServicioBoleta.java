package cl.ferreteria.order.servicio;

import cl.ferreteria.comun.errores.ExcepcionNegocio;
import cl.ferreteria.order.cliente.ClienteCatalogo;
import cl.ferreteria.order.dto.BoletaRespuesta;
import cl.ferreteria.order.modelo.Boleta;
import cl.ferreteria.order.modelo.DetalleBoleta;
import cl.ferreteria.order.modelo.EstadoBoleta;
import cl.ferreteria.order.repositorio.RepositorioBoleta;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Consulta de boletas, cambio de estado y reportes del panel. */
@Service
public class ServicioBoleta {

    private final RepositorioBoleta repositorio;
    private final ClienteCatalogo catalogo;

    public ServicioBoleta(RepositorioBoleta repositorio, ClienteCatalogo catalogo) {
        this.repositorio = repositorio;
        this.catalogo = catalogo;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<BoletaRespuesta> listar() {
        return convertir(repositorio.findAllByOrderByFechaDesc());
    }

    @Transactional(readOnly = true)
    public List<BoletaRespuesta> porEstado(String estado) {
        if (!EstadoBoleta.esValido(estado)) {
            throw new ExcepcionNegocio("El estado " + estado + " no existe");
        }
        return convertir(repositorio.findByEstadoOrderByFechaDesc(estado));
    }

    /** Historial de compras de una persona. */
    @Transactional(readOnly = true)
    public List<BoletaRespuesta> porCorreo(String correo) {
        return convertir(repositorio.findByCorreoOrderByFechaDesc(
                correo == null ? "" : correo.trim().toLowerCase()));
    }

    @Transactional(readOnly = true)
    public BoletaRespuesta buscar(Long numero) {
        return BoletaRespuesta.de(obtener(numero));
    }

    /**
     * Busca una boleta revisando que quien la pide tenga derecho a verla.
     *
     * Un cliente solo puede ver SUS boletas. Sin esta revision, cualquiera
     * podria escribir /api/v1/boletas/1002 y leer la compra de otra persona,
     * con su nombre y su direccion.
     */
    @Transactional(readOnly = true)
    public BoletaRespuesta buscarComoDuenio(Long numero, String correo) {
        Boleta boleta = obtener(numero);

        if (!boleta.getCorreo().equalsIgnoreCase(correo)) {
            // Se responde 404 y no 403 a proposito: si dijeramos "existe pero
            // no es suya", estariamos confirmando que esa boleta existe.
            throw new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                    "No existe la boleta " + numero);
        }

        return BoletaRespuesta.de(boleta);
    }

    // ---------- Cambio de estado ----------

    /**
     * Cambia el estado de una boleta desde el panel.
     *
     * Al CANCELAR se devuelve el stock al inventario: los productos de una
     * compra anulada vuelven a estar disponibles para vender.
     */
    @Transactional
    public BoletaRespuesta cambiarEstado(Long numero, String estadoNuevo) {
        Boleta boleta = obtener(numero);
        String estadoAnterior = boleta.getEstado();

        if (estadoAnterior.equals(estadoNuevo)) {
            return BoletaRespuesta.de(boleta);
        }

        if (EstadoBoleta.ENTREGADA.equals(estadoAnterior)) {
            throw new ExcepcionNegocio(
                    "Una boleta ya entregada no se puede cambiar de estado");
        }

        // Cancelar: devolver el stock.
        if (EstadoBoleta.CANCELADA.equals(estadoNuevo)) {
            for (DetalleBoleta d : boleta.getDetalles()) {
                catalogo.devolverStockSinFallar(d.getProductoCodigo(), d.getCantidad());
            }
        }

        // Reactivar una boleta cancelada: hay que volver a descontar.
        if (EstadoBoleta.CANCELADA.equals(estadoAnterior)) {
            for (DetalleBoleta d : boleta.getDetalles()) {
                catalogo.moverStock(d.getProductoCodigo(), d.getCantidad());
            }
        }

        boleta.setEstado(estadoNuevo);
        return BoletaRespuesta.de(repositorio.save(boleta));
    }

    // ---------- Reportes del panel ----------

    /**
     * Numeros para el dashboard y la pagina de reportes.
     * Las boletas canceladas no cuentan como venta.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> reportes() {
        Map<String, Object> reporte = new LinkedHashMap<>();

        BigDecimal vendido = repositorio.sumarVentas();
        long compras = repositorio.contarVentas();

        reporte.put("totalVendido", vendido);
        reporte.put("cantidadCompras", compras);

        // Promedio por compra, para la tarjeta del dashboard.
        reporte.put("promedioPorCompra", compras == 0
                ? BigDecimal.ZERO
                : vendido.divide(BigDecimal.valueOf(compras), 0, java.math.RoundingMode.HALF_UP));

        // Cuantas boletas hay en cada estado.
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (String estado : EstadoBoleta.TODOS) {
            porEstado.put(estado, 0L);
        }
        for (Object[] fila : repositorio.contarPorEstado()) {
            porEstado.put((String) fila[0], (Long) fila[1]);
        }
        reporte.put("porEstado", porEstado);

        // Los 10 productos mas vendidos.
        List<Map<String, Object>> masVendidos = repositorio.productosMasVendidos()
                .stream()
                .limit(10)
                .map(fila -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", fila[0]);
                    item.put("nombre", fila[1]);
                    item.put("unidades", fila[2]);
                    item.put("ingresos", fila[3]);
                    return item;
                })
                .toList();
        reporte.put("masVendidos", masVendidos);

        return reporte;
    }

    // ---------- Apoyo ----------

    private Boleta obtener(Long numero) {
        return repositorio.findById(numero)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe la boleta " + numero));
    }

    private List<BoletaRespuesta> convertir(List<Boleta> boletas) {
        return boletas.stream().map(BoletaRespuesta::de).toList();
    }
}
