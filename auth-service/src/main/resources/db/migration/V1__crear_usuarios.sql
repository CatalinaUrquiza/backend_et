-- Tabla de usuarios del sistema.
--
-- Los largos de cada columna salen directo de las reglas del anexo de la
-- pauta, para que la base rechace lo mismo que rechaza el formulario.
--
-- Esta es la tabla USUARIO del modelo relacional que pide la pauta:
--   USUARIO -> BOLETA -> DETALLE_BOLETA <- PRODUCTO <- CATEGORIA
-- Por eso auth-service es el primer servicio que hay que levantar: las
-- boletas de order-service apuntan a esta tabla.

CREATE TABLE usuarios (
    id               BIGINT       NOT NULL AUTO_INCREMENT,

    -- RUN sin puntos ni guion, entre 7 y 9 caracteres (ej: 190110222).
    run              VARCHAR(9)   NOT NULL,

    nombre           VARCHAR(50)  NOT NULL,
    apellidos        VARCHAR(100) NOT NULL,

    -- Solo dominios duoc.cl, profesor.duoc.cl y gmail.com (se valida en Java).
    correo           VARCHAR(100) NOT NULL,

    -- Huella BCrypt de la clave, NUNCA la clave escrita por el usuario.
    -- BCrypt ocupa 60 caracteres; se deja 100 por si se cambia de algoritmo.
    clave            VARCHAR(100) NOT NULL,

    -- Opcional segun la pauta.
    fecha_nacimiento DATE         NULL,

    region           VARCHAR(100) NOT NULL,
    comuna           VARCHAR(100) NOT NULL,
    direccion        VARCHAR(300) NOT NULL,

    -- ADMIN, VENDEDOR o CLIENTE.
    rol              VARCHAR(20)  NOT NULL,

    -- Borrado logico: al "eliminar" un usuario se deja en 0 y no se borra la
    -- fila. Asi sus boletas no quedan apuntando a un usuario que ya no existe.
    activo           TINYINT(1)   NOT NULL DEFAULT 1,

    creado_en        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_usuarios PRIMARY KEY (id),

    -- No puede haber dos cuentas con el mismo correo ni con el mismo RUN.
    CONSTRAINT uk_usuarios_correo UNIQUE (correo),
    CONSTRAINT uk_usuarios_run    UNIQUE (run),

    -- La base tambien se defiende: solo acepta los tres roles del sistema.
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('ADMIN', 'VENDEDOR', 'CLIENTE'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- El login busca por correo en cada intento: con indice es inmediato.
CREATE INDEX ix_usuarios_correo ON usuarios (correo);
