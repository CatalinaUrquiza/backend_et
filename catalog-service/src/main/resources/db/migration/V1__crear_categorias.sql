-- Tabla de categorias.
--
-- En la entrega anterior la categoria era solo un texto suelto dentro de la
-- tabla de productos. Eso permitia escribir "pinturas", "Pinturas" o
-- "pintura" en distintas filas y que fueran categorias diferentes sin que
-- nadie se diera cuenta.
--
-- Ahora es una tabla propia, con su llave foranea desde productos. Es la
-- relacion CATEGORIA -> PRODUCTO del modelo que pide la pauta.
--
-- El id es texto y no un numero correlativo a proposito: el frontend ya lo
-- usa asi en las direcciones de la tienda (/categoria/construccion), lo que
-- deja URLs que se entienden al leerlas.

CREATE TABLE categorias (
    -- Identificador corto y sin acentos: construccion, pinturas, jardin...
    id      VARCHAR(50)  NOT NULL,

    -- Nombre que se muestra: "Materiales de Construcción"
    nombre  VARCHAR(100) NOT NULL,

    -- Baja logica, igual que en usuarios: una categoria con productos
    -- asociados no se borra, se desactiva.
    activa  TINYINT(1)   NOT NULL DEFAULT 1,

    CONSTRAINT pk_categorias PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
