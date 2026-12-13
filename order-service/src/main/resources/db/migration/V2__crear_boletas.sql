-- Tabla BOLETA del modelo que pide la pauta:
--   USUARIO -> BOLETA -> DETALLE_BOLETA <- PRODUCTO <- CATEGORIA
--
-- Por eso order-service se levanta DESPUES de auth y de catalog: esta tabla
-- apunta a usuarios, y detalle_boleta apunta a productos. Si esas tablas no
-- existen todavia, la llave foranea no se puede crear.

CREATE TABLE boletas (
    -- La numeracion parte en 1001, igual que en el frontend.
    numero       BIGINT       NOT NULL AUTO_INCREMENT,

    fecha        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Quien compro. Queda en NULL si la compra se hizo sin iniciar sesion.
    usuario_id   BIGINT       NULL,

    -- Datos de contacto GUARDADOS en la boleta.
    -- Se copian a proposito: si manana el cliente cambia su correo o su
    -- apellido, la boleta antigua tiene que seguir diciendo lo que decia el
    -- dia de la compra. Un documento de venta no se edita hacia atras.
    correo       VARCHAR(100) NOT NULL,
    nombre       VARCHAR(160) NOT NULL,

    -- 'despacho' o 'retiro'. Las dos son gratis.
    entrega      VARCHAR(20)  NOT NULL,

    -- Vacia cuando se retira en tienda.
    direccion    VARCHAR(400) NOT NULL DEFAULT '',

    -- Suma de los productos, antes del cupon.
    subtotal     DECIMAL(12, 2) NOT NULL,
    descuento    DECIMAL(12, 2) NOT NULL DEFAULT 0,

    -- Codigo del cupon aplicado. Vacio si no se uso ninguno.
    cupon        VARCHAR(30)  NOT NULL DEFAULT '',

    -- Lo que efectivamente se pago: subtotal - descuento.
    total        DECIMAL(12, 2) NOT NULL,

    -- Pendiente, Enviada, Entregada o Cancelada.
    estado       VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',

    CONSTRAINT pk_boletas PRIMARY KEY (numero),

    -- Si el usuario se da de baja, su boleta NO se borra: queda en NULL.
    -- Una venta es un hecho que ya ocurrio y tiene que seguir en los reportes.
    CONSTRAINT fk_boletas_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE SET NULL,

    CONSTRAINT ck_boletas_entrega CHECK (entrega IN ('despacho', 'retiro')),
    CONSTRAINT ck_boletas_estado  CHECK (estado IN ('Pendiente', 'Enviada', 'Entregada', 'Cancelada')),
    CONSTRAINT ck_boletas_montos  CHECK (subtotal >= 0 AND descuento >= 0 AND total >= 0)
) ENGINE = InnoDB AUTO_INCREMENT = 1001 DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- "Mis compras" busca por correo; el panel ordena por fecha.
CREATE INDEX ix_boletas_correo ON boletas (correo);
CREATE INDEX ix_boletas_fecha  ON boletas (fecha);
