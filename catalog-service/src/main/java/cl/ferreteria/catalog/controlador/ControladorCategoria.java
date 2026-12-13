package cl.ferreteria.catalog.controlador;

import cl.ferreteria.catalog.dto.CategoriaRespuesta;
import cl.ferreteria.catalog.dto.PeticionCategoria;
import cl.ferreteria.catalog.servicio.ServicioCategoria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Categorias de productos.
 *
 * Ver categorias es publico, porque el menu de la tienda las necesita antes
 * de que nadie inicie sesion. Crearlas, editarlas y eliminarlas es solo ADMIN.
 */
@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Categorías de la tienda")
public class ControladorCategoria {

    private final ServicioCategoria servicio;

    public ControladorCategoria(ServicioCategoria servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar categorías", description = "Público: alimenta el menú.")
    public ResponseEntity<List<CategoriaRespuesta>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Ver una categoría")
    public ResponseEntity<CategoriaRespuesta> buscar(@PathVariable String id) {
        return ResponseEntity.ok(servicio.buscar(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear una categoría",
               description = "Si no se envía el identificador, se genera a "
                           + "partir del nombre: \"Gasfitería Fina\" → \"gasfiteria-fina\".")
    public ResponseEntity<CategoriaRespuesta> crear(
            @Valid @RequestBody PeticionCategoria peticion) {

        CategoriaRespuesta creada = servicio.crear(peticion);
        return ResponseEntity.created(URI.create("/api/v1/categorias/" + creada.id()))
                .body(creada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar una categoría",
               description = "Solo cambia el nombre: el identificador no se "
                           + "toca porque los productos lo apuntan.")
    public ResponseEntity<CategoriaRespuesta> editar(
            @PathVariable String id,
            @Valid @RequestBody PeticionCategoria peticion) {

        return ResponseEntity.ok(servicio.editar(id, peticion));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Dar de baja una categoría",
               description = "Se niega si la categoría todavía tiene productos.")
    public ResponseEntity<Void> desactivar(@PathVariable String id) {
        servicio.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
