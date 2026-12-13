package cl.ferreteria.auth.servicio;

import cl.ferreteria.auth.dto.PeticionLogin;
import cl.ferreteria.auth.dto.PeticionRegistro;
import cl.ferreteria.auth.dto.RespuestaAutenticacion;
import cl.ferreteria.auth.dto.UsuarioRespuesta;
import cl.ferreteria.auth.modelo.Usuario;
import cl.ferreteria.auth.repositorio.RepositorioUsuario;
import cl.ferreteria.comun.errores.ExcepcionNegocio;
import cl.ferreteria.comun.seguridad.JwtService;
import cl.ferreteria.comun.seguridad.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro, inicio de sesion y renovacion de token.
 *
 * Toda la logica vive aca y no en el controlador. El controlador solo recibe
 * la peticion y entrega la respuesta; asi esta clase se puede probar sola, sin
 * levantar el servidor web.
 */
@Service
public class ServicioAutenticacion {

    private final RepositorioUsuario repositorio;
    private final PasswordEncoder codificador;
    private final JwtService jwtService;

    public ServicioAutenticacion(RepositorioUsuario repositorio,
                                 PasswordEncoder codificador,
                                 JwtService jwtService) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.jwtService = jwtService;
    }

    /**
     * Crea una cuenta desde la tienda. El rol es siempre CLIENTE: no se recibe
     * del formulario, se fija aca.
     */
    @Transactional
    public RespuestaAutenticacion registrar(PeticionRegistro peticion) {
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

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(peticion.nombre().trim());
        usuario.setApellidos(peticion.apellidos().trim());
        usuario.setCorreo(correo);
        // La clave se guarda como huella BCrypt, nunca como texto.
        usuario.setClave(codificador.encode(peticion.clave()));
        usuario.setFechaNacimiento(peticion.fechaNacimiento());
        usuario.setRegion(peticion.region().trim());
        usuario.setComuna(peticion.comuna().trim());
        usuario.setDireccion(peticion.direccion().trim());
        usuario.setRol(Roles.CLIENTE);
        usuario.setActivo(true);

        Usuario guardado = repositorio.save(usuario);

        // Queda con la sesion iniciada, sin tener que escribir la clave otra vez.
        return emitirTokens(guardado);
    }

    /**
     * Revisa correo y clave, y si calzan entrega los dos tokens.
     *
     * Si el correo no existe o la clave esta mala, el mensaje es el MISMO en
     * los dos casos. Es a proposito: si dijeramos "ese correo no existe",
     * cualquiera podria ir probando correos para averiguar quien tiene cuenta.
     */
    @Transactional(readOnly = true)
    public RespuestaAutenticacion iniciarSesion(PeticionLogin peticion) {
        String correo = normalizar(peticion.correo());

        Usuario usuario = repositorio.findByCorreo(correo)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.UNAUTHORIZED,
                        "Correo o clave incorrectos"));

        if (!codificador.matches(peticion.clave(), usuario.getClave())) {
            throw new ExcepcionNegocio(HttpStatus.UNAUTHORIZED,
                    "Correo o clave incorrectos");
        }

        if (!usuario.isActivo()) {
            throw new ExcepcionNegocio(HttpStatus.FORBIDDEN,
                    "Esta cuenta esta desactivada. Comuniquese con el administrador.");
        }

        return emitirTokens(usuario);
    }

    /**
     * Entrega un token de acceso nuevo a cambio de uno de refresco valido.
     *
     * Se revisa de nuevo contra la base en vez de confiar solo en el token:
     * si al usuario le cambiaron el rol o lo desactivaron despues de que
     * inicio sesion, el token nuevo ya sale corregido.
     */
    @Transactional(readOnly = true)
    public RespuestaAutenticacion renovar(String tokenDeRefresco) {

        if (!jwtService.esValido(tokenDeRefresco)) {
            throw new ExcepcionNegocio(HttpStatus.UNAUTHORIZED,
                    "El token de refresco no es válido o ya venció");
        }

        // Un token de acceso NO sirve para renovar: tiene que ser de refresco.
        if (!jwtService.esDeRefresco(tokenDeRefresco)) {
            throw new ExcepcionNegocio(HttpStatus.UNAUTHORIZED,
                    "Debe enviar un token de refresco, no uno de acceso");
        }

        String correo = jwtService.obtenerCorreo(tokenDeRefresco);

        Usuario usuario = repositorio.findByCorreo(correo)
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.UNAUTHORIZED,
                        "El usuario del token ya no existe"));

        if (!usuario.isActivo()) {
            throw new ExcepcionNegocio(HttpStatus.FORBIDDEN,
                    "Esta cuenta esta desactivada");
        }

        return emitirTokens(usuario);
    }

    /** Datos del usuario que viene en el token, para la pantalla de perfil. */
    @Transactional(readOnly = true)
    public UsuarioRespuesta buscarPorCorreo(String correo) {
        return UsuarioRespuesta.de(obtenerPorCorreo(correo));
    }

    /** Busca al usuario o avisa que no existe. Lo reutiliza ServicioUsuario. */
    @Transactional(readOnly = true)
    public Usuario obtenerPorCorreo(String correo) {
        return repositorio.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new ExcepcionNegocio(HttpStatus.NOT_FOUND,
                        "No se encontró el usuario " + correo));
    }

    /** Arma los dos tokens para un usuario ya verificado. */
    private RespuestaAutenticacion emitirTokens(Usuario usuario) {
        String acceso = jwtService.generarAcceso(
                usuario.getCorreo(), usuario.getRol(), usuario.getId());
        String refresco = jwtService.generarRefresco(
                usuario.getCorreo(), usuario.getRol(), usuario.getId());

        return RespuestaAutenticacion.de(acceso, refresco,
                jwtService.segundosDeAcceso(), UsuarioRespuesta.de(usuario));
    }

    /** Los correos se guardan y se buscan siempre en minusculas y sin espacios. */
    private String normalizar(String correo) {
        return correo == null ? null : correo.trim().toLowerCase();
    }
}
