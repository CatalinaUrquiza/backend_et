-- Cupones de descuento.
--
-- En el frontend el cupon estaba escrito dentro del codigo
-- (src/datos/cupones.js). Como tabla, el administrador puede crear o
-- desactivar cupones sin que nadie tenga que tocar el programa.

CREATE TABLE cupones (
    codigo      VARCHAR(30) NOT NULL,
    porcentaje  INT         NOT NULL,
    activo      TINYINT(1)  NOT NULL DEFAULT 1,

    CONSTRAINT pk_cupones PRIMARY KEY (codigo),
    CONSTRAINT ck_cupones_porcentaje CHECK (porcentaje > 0 AND porcentaje <= 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
