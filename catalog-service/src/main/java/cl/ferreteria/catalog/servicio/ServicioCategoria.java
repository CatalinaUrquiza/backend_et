package cl.ferreteria.catalog.servicio;

import cl.ferreteria.catalog.dto.CategoriaRespuesta;
import cl.ferreteria.catalog.dto.PeticionCategoria;
import cl.ferreteria.catalog.modelo.Categoria;
import cl.ferreteria.catalog.repositorio.RepositorioCategoria;
import cl.ferreteria.catalog.repositorio.RepositorioProducto;
import cl.ferreteria.comun.errores.ExcepcionNegocio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;

/** Mantenedor de categorias. */
@Service
public class ServicioCategoria {

    private final RepositorioCategoria repositorio;
    private final RepositorioProducto repositorioProducto;

    public ServicioCategoria(RepositorioCategoria repositorio,
                             RepositorioProducto repositorioProducto) {
        this.repositorio = repositorio;
        this.repositorioProducto = repositorioProducto;
    }

    @Transactional(readOnly = true)
    public List<CategoriaRespuesta> listar() {
        return repositorio.findByActivaTrueOrderByNombreAsc()
                .stream()
                .map(CategoriaRespuesta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaRespuesta buscar(String id) {
        return CategoriaRespuesta.de(obtener(id));
    }

    @Transactional
    public CategoriaRespuesta crear(PeticionCategoria peticion) {
        String nombre = peticion.nombre().trim();

        // Si no mandan id, se arma a partir del nombre.
        String id = (peticion.id() == null || peticion.id().isBlank())
                ? crearId(nombre)
                : peticion.id().trim().toLowerCase();

        if (repositorio.existsById(id)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe una categoría con el identificador " + id);
        }
        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe una categoría llamada " + nombre);
        }

        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNombre(nombre);
        categoria.setActiva(true);

        return CategoriaRespuesta.de(repositorio.save(categoria));
    }

    /** Solo cambia el nombre: el id no se toca porque los productos lo apuntan. */
    @Transactional
    public CategoriaRespuesta editar(String id, PeticionCategoria peticion) {
        Categoria categoria = obtener(id);
        String nombre = peticion.nombre().trim();

        if (!categoria.getNombre().equalsIgnoreCase(nombre)
                && repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe otra categoría llamada " + nombre);
        }

        categoria.setNombre(nombre);
        return CategoriaRespuesta.de(repositorio.save(categoria));
    }

    /**
     * Da de baja una categoria.
     *
     * Se niega si todavia tiene productos: si se desactivara igual, esos
     * productos quedarian en una categoria que la tienda ya no muestra y
     * desaparecerian del catalogo sin que nadie entienda por que.
     */
    @Transactional
    public void desactivar(String id) {
        Categoria categoria = obtener(id);

        if (repositorioProducto.existsByCategoriaIdAndActivoTrue(id)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "No se puede eliminar la categoría porque todavía tiene productos. "
                    + "Muévalos o déselos de baja primero.");
        }

        categoria.setActiva(false);
        repositorio.save(categoria);
    }

    /** Busca la categoria o avisa que no existe. La usa ServicioProducto. */
    @Transactional(readOnly = true)
    public Categoria obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe la categoría " + id));
    }

    /**
     * "Gasfitería Fina" -> "gasfiteria-fina"
     *
     * Es la misma regla que el frontend ya tiene en crearId(), copiada aqui
     * para que una categoria creada desde la API y una creada desde la
     * pagina terminen con el mismo identificador.
     *
     * NFD separa cada letra de su acento, y el replace borra los acentos
     * sueltos: asi "í" queda como "i".
     */
    public static String crearId(String nombre) {
        String sinAcentos = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        return sinAcentos.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
