-- Tabla de productos.
--
-- Los largos y los limites salen del anexo de la pauta. Tres diferencias con
-- la tabla que traia la entrega anterior:
--
--  1. La categoria ahora es una llave foranea a la tabla categorias, no un
--     texto suelto.
--  2. Se agrega la columna descripcion, que la pauta pide (opcional, max 500).
--  3. El precio minimo pasa de "mayor que 0" a "mayor o igual a 0": la pauta
--     dice textual "Min: 0 (se considerará un producto FREE)".

CREATE TABLE productos (
    -- "Código producto" de la pauta: texto, minimo 3 caracteres.
    -- En la API se publica como "id", porque es lo que identifica al recurso.
    codigo        VARCHAR(20)    NOT NULL,

    nombre        VARCHAR(100)   NOT NULL,

    -- Opcional, maximo 500 caracteres.
    descripcion   VARCHAR(500)   NULL,

    -- DECIMAL y no DOUBLE: con dinero nunca se usan decimales aproximados,
    -- porque los redondeos se van acumulando.
    precio        DECIMAL(12, 2) NOT NULL,

    -- Solo si el producto esta en oferta.
    precio_oferta DECIMAL(12, 2) NULL,

    marca         VARCHAR(100)   NULL,

    categoria_id  VARCHAR(50)    NOT NULL,

    subcategoria  VARCHAR(100)   NULL,
    unidad        VARCHAR(50)    NULL,
    imagen        VARCHAR(500)   NULL,

    stock         INT            NOT NULL DEFAULT 0,

    -- Opcional: avisa cuando el stock baja de este numero.
    stock_critico INT            NULL,

    activo        TINYINT(1)     NOT NULL DEFAULT 1,

    CONSTRAINT pk_productos PRIMARY KEY (codigo),

    -- Un producto no puede quedar en una categoria que no existe.
    CONSTRAINT fk_productos_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias (id),

    -- La base tambien revisa las reglas, no solo Java.
    CONSTRAINT ck_productos_precio  CHECK (precio >= 0),
    CONSTRAINT ck_productos_oferta  CHECK (
        precio_oferta IS NULL OR (precio_oferta >= 0 AND precio_oferta < precio)),
    CONSTRAINT ck_productos_stock   CHECK (stock >= 0),
    CONSTRAINT ck_productos_critico CHECK (stock_critico IS NULL OR stock_critico >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- La tienda filtra por categoria todo el tiempo.
CREATE INDEX ix_productos_categoria ON productos (categoria_id);

-- La pagina de ofertas busca los que tienen precio rebajado.
CREATE INDEX ix_productos_oferta ON productos (precio_oferta);
