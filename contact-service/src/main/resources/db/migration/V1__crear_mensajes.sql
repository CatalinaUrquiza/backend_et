CREATE TABLE mensajes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    comentario VARCHAR(500) NOT NULL,
    leido BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en DATETIME NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_mensajes_creado_en (creado_en)
);
