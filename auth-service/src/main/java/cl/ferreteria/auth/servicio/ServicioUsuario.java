package cl.ferreteria.auth.servicio;

import cl.ferreteria.auth.dto.PeticionCambiarClave;
import cl.ferreteria.auth.dto.PeticionPerfil;
import cl.ferreteria.auth.dto.PeticionUsuario;
import cl.ferreteria.auth.dto.UsuarioRespuesta;
import cl.ferreteria.auth.modelo.Usuario;
import cl.ferreteria.auth.repositorio.RepositorioUsuario;
import cl.ferreteria.comun.errores.ExcepcionNegocio;
import cl.ferreteria.comun.seguridad.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Mantenedor de usuarios del panel de administracion, mas la edicion del
 * perfil propio.
 *
 * En la entrega anterior faltaban estos endpoints: no se podia crear un
 * usuario desde el panel, ni cambiarle el rol, ni editar el perfil propio.
 */
@Service
public class ServicioUsuario {

    private final RepositorioUsuario repositorio;
    private final PasswordEncoder codificador;

    public ServicioUsuario(RepositorioUsuario repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    // ---------- Consultas ----------

    /** Lista los usuarios vigentes para la tabla del panel. */
    @Transactional(readOnly = true)
    public List<UsuarioRespuesta> listar() {
        return repositorio.findByActivoTrueOrderByApellidosAsc()
                .stream()
                .map(UsuarioRespuesta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioRespuesta buscar(Long id) {
        return UsuarioRespuesta.de(obtener(id));
    }

    /** Total de usuarios vigentes, para la tarjeta del dashboard. */
    @Transactional(readOnly = true)
    public long contar() {
        return repositorio.countByActivoTrue();
    }

    // ---------- Mantenedor del administrador ----------

    /** Crea un usuario desde el panel, con el rol que elija el administrador. */
    @Transactional
    public UsuarioRespuesta crear(PeticionUsuario peticion) {
        String correo = normalizar(peticion.correo());
        String run = peticion.run().trim().toUpperCase();

        if (repositorio.existsByCorreo(correo)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe una cuenta con el correo " + correo);
        }
        if (repositorio.existsByRun(run)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe una cuenta con el RUN " + run);
        }
        // Al crear, la clave si es obligatoria.
        if (peticion.clave() == null || peticion.clave().isBlank()) {
            throw new ExcepcionNegocio("La clave es obligatoria al crear un usuario");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setClave(codificador.encode(peticion.clave()));
        usuario.setRol(peticion.rol());
        usuario.setActivo(true);
        copiarDatosPersonales(usuario, peticion);

        return UsuarioRespuesta.de(repositorio.save(usuario));
    }

    /**
     * Edita un usuario desde el panel.
     * Si el campo clave viene vacio, se conserva la que tenia.
     */
    @Transactional
    public UsuarioRespuesta editar(Long id, PeticionUsuario peticion) {
        Usuario usuario = obtener(id);

        String correo = normalizar(peticion.correo());
        String run = peticion.run().trim().toUpperCase();

        // Solo reclama si el correo o el RUN son de OTRO usuario.
        if (!usuario.getCorreo().equals(correo) && repositorio.existsByCorreo(correo)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe otra cuenta con el correo " + correo);
        }
        if (!usuario.getRun().equals(run) && repositorio.existsByRun(run)) {
            throw new ExcepcionNegocio(HttpStatus.CONFLICT,
                    "Ya existe otra cuenta con el RUN " + run);
        }

        // Si se le quita el rol de ADMIN, revisar que no sea el ultimo.
        if (Roles.ADMIN.equals(usuario.getRol()) && !Roles.ADMIN.equals(peticion.rol())) {
            revisarQueNoSeaElUltimoAdmin();
        }

        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setRol(peticion.rol());
        copiarDatosPersonales(usuario, peticion);

        if (peticion.clave() != null && !peticion.clave().isBlank()) {
            usuario.setClave(codificador.encode(peticion.clave()));
        }

        return UsuarioRespuesta.de(repositorio.save(usuario));
    }

    /** Cambia solo el rol, sin tocar el resto de los datos. */
    @Transactional
    public UsuarioRespuesta cambiarRol(Long id, String rolNuevo) {
        Usuario usuario = obtener(id);

        if (Roles.ADMIN.equals(usuario.getRol()) && !Roles.ADMIN.equals(rolNuevo)) {
            revisarQueNoSeaElUltimoAdmin();
        }

        usuario.setRol(rolNuevo);
        return UsuarioRespuesta.de(repositorio.save(usuario));
    }

    /**
     * Da de baja a un usuario.
     *
     * Es un borrado LOGICO: la fila se conserva y solo se marca activo = false.
     * Si se borrara de verdad, las boletas que ese usuario compro quedarian
     * apuntando a un usuario que ya no existe y se rompe el modelo relacional.
     */
    @Transactional
    public void desactivar(Long id, String correoDeQuienPide) {
        Usuario usuario = obtener(id);

        // Nadie puede darse de baja a si mismo por accidente.
        if (usuario.getCorreo().equalsIgnoreCase(correoDeQuienPide)) {
            throw new ExcepcionNegocio("No puede desactivar su propia cuenta");
        }

        if (Roles.ADMIN.equals(usuario.getRol())) {
            revisarQueNoSeaElUltimoAdmin();
        }

        usuario.setActivo(false);
        repositorio.save(usuario);
    }

    // ---------- Perfil propio ----------

    /** Un usuario edita sus propios datos. No puede cambiar correo, RUN ni rol. */
    @Transactional
    public UsuarioRespuesta editarPerfil(String correo, PeticionPerfil peticion) {
        Usuario usuario = buscarPorCorreo(correo);

        usuario.setNombre(peticion.nombre().trim());
        usuario.setApellidos(peticion.apellidos().trim());
        usuario.setFechaNacimiento(peticion.fechaNacimiento());
        usuario.setRegion(peticion.region().trim());
        usuario.setComuna(peticion.comuna().trim());
        usuario.setDireccion(peticion.direccion().trim());

        return UsuarioRespuesta.de(repositorio.save(usuario));
    }

    /** Cambia la clave propia, pidiendo primero la actual. */
    @Transactional
    public void cambiarClave(String correo, PeticionCambiarClave peticion) {
        Usuario usuario = buscarPorCorreo(correo);

        if (!codificador.matches(peticion.claveActual(), usuario.getClave())) {
            throw new ExcepcionNegocio(HttpStatus.UNAUTHORIZED, "La clave actual no es correcta");
        }

        usuario.setClave(codificador.encode(peticion.claveNueva()));
        repositorio.save(usuario);
    }

    // ---------- Apoyo ----------

    private Usuario obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No existe el usuario con id " + id));
    }

    private Usuario buscarPorCorreo(String correo) {
        return repositorio.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No se encontró el usuario " + correo));
    }

    /**
     * Impide quedarse sin ningun administrador. Sin esta revision, el sistema
     * se puede dejar sin nadie que pueda entrar al panel, y no habria forma de
     * arreglarlo sin tocar la base a mano.
     */
    private void revisarQueNoSeaElUltimoAdmin() {
        if (repositorio.countByRolAndActivoTrue(Roles.ADMIN) <= 1) {
            throw new ExcepcionNegocio(
                    "No se puede dejar el sistema sin administradores");
        }
    }

    /** Campos personales que son iguales en crear y en editar. */
    private void copiarDatosPersonales(Usuario usuario, PeticionUsuario peticion) {
        usuario.setNombre(peticion.nombre().trim());
        usuario.setApellidos(peticion.apellidos().trim());
        usuario.setFechaNacimiento(peticion.fechaNacimiento());
        usuario.setRegion(peticion.region().trim());
        usuario.setComuna(peticion.comuna().trim());
        usuario.setDireccion(peticion.direccion().trim());
    }

    private String normalizar(String correo) {
        return correo == null ? null : correo.trim().toLowerCase();
    }
}
