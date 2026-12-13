package cl.ferreteria.catalog.servicio;

import cl.ferreteria.catalog.dto.PeticionProducto;
import cl.ferreteria.catalog.dto.ProductoRespuesta;
import cl.ferreteria.catalog.modelo.Producto;
import cl.ferreteria.catalog.repositorio.RepositorioProducto;
import cl.ferreteria.comun.errores.ExcepcionNegocio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Mantenedor de productos, buscador de la tienda y control de stock. */
@Service
public class ServicioProducto {

    private final RepositorioProducto repositorio;
    private final ServicioCategoria servicioCategoria;

    public ServicioProducto(RepositorioProducto repositorio,
                            ServicioCategoria servicioCategoria) {
        this.repositorio = repositorio;
        this.servicioCategoria = servicioCategoria;
    }

    // ---------- Consultas de la tienda ----------

    @Transactional(readOnly = true)
    public List<ProductoRespuesta> listar() {
        return convertir(repositorio.findByActivoTrueOrderByNombreAsc());
    }

    @Transactional(readOnly = true)
    public ProductoRespuesta buscarPorCodigo(String codigo) {
        return ProductoRespuesta.de(obtener(codigo));
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuesta> porCategoria(String categoriaId) {
        // Revisa que la categoria exista: si no, devuelve 404 en vez de una
        // lista vacia, que haria pensar que la categoria esta sin productos.
        servicioCategoria.obtener(categoriaId);
        return convertir(repositorio.findByCategoriaIdAndActivoTrueOrderByNombreAsc(categoriaId));
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuesta> ofertas() {
        return convertir(repositorio.findByPrecioOfertaIsNotNullAndActivoTrueOrderByNombreAsc());
    }

    /** Buscador con filtros. Los que vengan vacios no se aplican. */
    @Transactional(readOnly = true)
    public List<ProductoRespuesta> buscar(String texto, String categoria,
                                          String marca, boolean soloOfertas) {
        return convertir(repositorio.buscar(
                vacioEsNulo(texto), vacioEsNulo(categoria), vacioEsNulo(marca), soloOfertas));
    }

    @Transactional(readOnly = true)
    public List<String> listarMarcas() {
        return repositorio.listarMarcas();
    }

    // ---------- Panel de administracion ----------

    @Transactional(readOnly = true)
    public long contar() {
        return repositorio.countByActivoTrue();
    }

    /** Listado de productos criticos que pide el diagrama del panel. */
    @Transactional(readOnly = true)
    public List<ProductoRespuesta> stockCritico() {
        return convertir(repositorio.buscarConStockCritico());
    }

    @Transactional
    public ProductoRespuesta crear(PeticionProducto peticion) {
        String codigo = peticion.id().trim().toUpperCase();

        if (repositorio.existsById(codigo)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe un producto con el código " + codigo);
        }

        Producto producto = new Producto();
        producto.setCodigo(codigo);
        copiarDatos(producto, peticion);
        producto.setActivo(true);

        return ProductoRespuesta.de(repositorio.save(producto));
    }

    @Transactional
    public ProductoRespuesta editar(String codigo, PeticionProducto peticion) {
        Producto producto = obtener(codigo);
        copiarDatos(producto, peticion);
        return ProductoRespuesta.de(repositorio.save(producto));
    }

    /** Baja logica: el producto se oculta de la tienda pero la fila se conserva. */
    @Transactional
    public void desactivar(String codigo) {
        Producto producto = obtener(codigo);
        producto.setActivo(false);
        repositorio.save(producto);
    }

    // ---------- Stock ----------

    /**
     * Descuenta stock al pagar una compra, o lo devuelve si la cantidad viene
     * en negativo. Lo llama order-service por REST.
     *
     * Dos revisiones importantes:
     *  - No deja el stock bajo cero: si alguien compra 5 y quedan 3, se
     *    rechaza la operacion completa en vez de dejar -2 unidades.
     *  - Es @Transactional: si falla a mitad de camino, no queda a medias.
     */
    @Transactional
    public ProductoRespuesta moverStock(String codigo, int cantidad) {
        Producto producto = obtener(codigo);

        int nuevoStock = producto.getStock() - cantidad;

        if (nuevoStock < 0) {
            throw new ExcepcionNegocio(
                    "Stock insuficiente de " + producto.getNombre()
                    + ". Quedan " + producto.getStock() + " y se pidieron " + cantidad + ".");
        }

        producto.setStock(nuevoStock);
        return ProductoRespuesta.de(repositorio.save(producto));
    }

    // ---------- Apoyo ----------

    private Producto obtener(String codigo) {
        return repositorio.findById(codigo == null ? "" : codigo.trim().toUpperCase())
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe el producto " + codigo));
    }

    /** Campos que son iguales al crear y al editar. */
    private void copiarDatos(Producto producto, PeticionProducto peticion) {
        // El precio de oferta tiene que ser menor que el normal: si no, no es
        // oferta. La base tambien lo revisa, pero aqui el mensaje se entiende.
        if (peticion.precioOferta() != null
                && peticion.precioOferta().compareTo(peticion.precio()) >= 0) {
            throw new ExcepcionNegocio(
                    "El precio de oferta debe ser menor que el precio normal");
        }

        producto.setNombre(peticion.nombre().trim());
        producto.setDescripcion(vacioEsNulo(peticion.descripcion()));
        producto.setPrecio(peticion.precio());
        producto.setPrecioOferta(peticion.precioOferta());
        producto.setMarca(vacioEsNulo(peticion.marca()));
        producto.setCategoria(servicioCategoria.obtener(peticion.categoria().trim()));
        producto.setSubcategoria(vacioEsNulo(peticion.subcategoria()));
        producto.setUnidad(vacioEsNulo(peticion.unidad()));
        producto.setImagen(vacioEsNulo(peticion.imagen()));
        producto.setStock(peticion.stock());
        producto.setStockCritico(peticion.stockCritico());
    }

    private List<ProductoRespuesta> convertir(List<Producto> productos) {
        return productos.stream().map(ProductoRespuesta::de).toList();
    }

    /** Un campo vacio se guarda como null, para no mezclar "" con null. */
    private String vacioEsNulo(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
