-- Tabla DETALLE_BOLETA: una fila por producto comprado.
--
-- Guarda el nombre y el precio del producto TAL COMO ESTABAN el dia de la
-- compra. Si despues sube el precio del cemento, la boleta antigua tiene que
-- seguir mostrando lo que el cliente pago, no lo que cuesta hoy.
--
-- Por eso aqui hay columnas "nombre" y "precio" aunque el producto ya las
-- tenga en su propia tabla: no es dato repetido por descuido, es la foto del
-- momento de la venta.

CREATE TABLE detalle_boleta (
    id              BIGINT         NOT NULL AUTO_INCREMENT,

    boleta_numero   BIGINT         NOT NULL,

    -- Apunta al producto. Es el lado PRODUCTO -> DETALLE_BOLETA del modelo.
    producto_codigo VARCHAR(20)    NOT NULL,

    -- Foto del producto al momento de comprar.
    nombre          VARCHAR(100)   NOT NULL,
    precio          DECIMAL(12, 2) NOT NULL,
    cantidad        INT            NOT NULL,

    -- precio * cantidad. Se guarda calculado para que los reportes no tengan
    -- que multiplicar en cada consulta.
    subtotal        DECIMAL(12, 2) NOT NULL,

    CONSTRAINT pk_detalle_boleta PRIMARY KEY (id),

    -- Si se borra una boleta, se van con ella sus lineas de detalle.
    CONSTRAINT fk_detalle_boleta
        FOREIGN KEY (boleta_numero) REFERENCES boletas (numero) ON DELETE CASCADE,

    -- El producto NO se puede borrar si aparece en una boleta. Por eso en
    -- catalog-service los productos se dan de baja de forma logica.
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_codigo) REFERENCES productos (codigo),

    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_montos   CHECK (precio >= 0 AND subtotal >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_detalle_boleta   ON detalle_boleta (boleta_numero);
CREATE INDEX ix_detalle_producto ON detalle_boleta (producto_codigo);
