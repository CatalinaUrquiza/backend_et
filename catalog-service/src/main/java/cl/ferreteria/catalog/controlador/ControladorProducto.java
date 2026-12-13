package cl.ferreteria.catalog.controlador;

import cl.ferreteria.catalog.dto.PeticionProducto;
import cl.ferreteria.catalog.dto.PeticionStock;
import cl.ferreteria.catalog.dto.ProductoRespuesta;
import cl.ferreteria.catalog.servicio.ServicioProducto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Productos del catalogo.
 *
 * Los permisos siguen los roles que define la pauta:
 *
 *   - Ver productos: PUBLICO. La tienda tiene que funcionar sin iniciar
 *     sesion, igual que cualquier tienda en internet.
 *   - Crear, editar y eliminar: solo ADMIN.
 *   - Listado de stock critico: ADMIN y VENDEDOR, porque la pauta dice que
 *     el vendedor "puede visualizar la lista de los productos y el detalle".
 *   - Mover stock: ADMIN o el propio order-service cuando confirma un pago.
 */
@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo de la tienda y mantenedor de productos")
public class ControladorProducto {

    private final ServicioProducto servicio;

    public ControladorProducto(ServicioProducto servicio) {
        this.servicio = servicio;
    }

    // ---------- Publico: lo que ve la tienda ----------

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar el catálogo",
               description = "Devuelve todos los productos vigentes. Público.")
    public ResponseEntity<List<ProductoRespuesta>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/buscar")
    @SecurityRequirements
    @Operation(summary = "Buscar productos con filtros",
               description = "Todos los filtros son opcionales; los que se dejen "
                           + "vacíos no se aplican.")
    public ResponseEntity<List<ProductoRespuesta>> buscar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String marca,
            @RequestParam(defaultValue = "false") boolean soloOfertas) {

        return ResponseEntity.ok(servicio.buscar(texto, categoria, marca, soloOfertas));
    }

    @GetMapping("/ofertas")
    @SecurityRequirements
    @Operation(summary = "Productos en oferta",
               description = "Los que tienen precio rebajado. Alimenta la página de ofertas.")
    public ResponseEntity<List<ProductoRespuesta>> ofertas() {
        return ResponseEntity.ok(servicio.ofertas());
    }

    @GetMapping("/marcas")
    @SecurityRequirements
    @Operation(summary = "Listar marcas",
               description = "Marcas distintas del catálogo, para el filtro de la tienda.")
    public ResponseEntity<List<String>> marcas() {
        return ResponseEntity.ok(servicio.listarMarcas());
    }

    @GetMapping("/categoria/{categoriaId}")
    @SecurityRequirements
    @Operation(summary = "Productos de una categoría")
    public ResponseEntity<List<ProductoRespuesta>> porCategoria(
            @PathVariable String categoriaId) {
        return ResponseEntity.ok(servicio.porCategoria(categoriaId));
    }

    @GetMapping("/{codigo}")
    @SecurityRequirements
    @Operation(summary = "Ver el detalle de un producto")
    public ResponseEntity<ProductoRespuesta> buscarUno(@PathVariable String codigo) {
        return ResponseEntity.ok(servicio.buscarPorCodigo(codigo));
    }

    // ---------- Panel de administracion ----------

    @GetMapping("/total")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Contar productos", description = "Para el dashboard.")
    public ResponseEntity<Long> contar() {
        return ResponseEntity.ok(servicio.contar());
    }

    @GetMapping("/criticos")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Productos con stock crítico",
               description = "Los que llegaron al mínimo configurado.")
    public ResponseEntity<List<ProductoRespuesta>> criticos() {
        return ResponseEntity.ok(servicio.stockCritico());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear un producto")
    public ResponseEntity<ProductoRespuesta> crear(
            @Valid @RequestBody PeticionProducto peticion) {

        ProductoRespuesta creado = servicio.crear(peticion);
        return ResponseEntity.created(URI.create("/api/v1/productos/" + creado.id()))
                .body(creado);
    }

    @PutMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar un producto")
    public ResponseEntity<ProductoRespuesta> editar(
            @PathVariable String codigo,
            @Valid @RequestBody PeticionProducto peticion) {

        return ResponseEntity.ok(servicio.editar(codigo, peticion));
    }

    @DeleteMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Dar de baja un producto",
               description = "Borrado lógico: sale de la tienda pero la fila "
                           + "se conserva, para no romper las boletas antiguas.")
    public ResponseEntity<Void> desactivar(@PathVariable String codigo) {
        servicio.desactivar(codigo);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{codigo}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Descontar o devolver stock",
               description = "Cantidad positiva descuenta, negativa devuelve. "
                           + "Lo usa order-service al confirmar o anular un pago.")
    public ResponseEntity<ProductoRespuesta> moverStock(
            @PathVariable String codigo,
            @Valid @RequestBody PeticionStock peticion) {

        return ResponseEntity.ok(servicio.moverStock(codigo, peticion.cantidad()));
    }
}
