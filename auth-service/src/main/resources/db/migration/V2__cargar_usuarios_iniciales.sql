-- Usuarios de prueba, los mismos que ya usaba el frontend.
--
-- Dos diferencias con los datos que estaban en el navegador:
--
--  1. El correo del administrador era admin@admin.com, que no cumple la regla
--     de dominios de la pauta. Ahora es admin@duoc.cl.
--  2. Las claves ya no se guardan como texto. Lo que va en la columna es la
--     huella BCrypt: a partir de ella no se puede recuperar la clave original,
--     asi que ni siquiera nosotros podemos leerlas.
--
-- Claves para entrar durante la presentacion:
--   admin@duoc.cl            admin
--   profe@profesor.duoc.cl   1234
--   vendedor@duoc.cl         1234
--   cliente@gmail.com        1234
--
-- Los RUN son validos: su digito verificador fue calculado con modulo 11.

INSERT INTO usuarios (run, nombre, apellidos, correo, clave, fecha_nacimiento,
                      region, comuna, direccion, rol) VALUES

('111111111', 'Administrador', 'General', 'admin@duoc.cl',
 '$2a$10$0stj70LWSMMGkVGKZRUuh.SWUW/FryPJmFSuopYGvG.UP6VO0Qpve', '1990-03-15',
 'Región Metropolitana de Santiago', 'Santiago', 'Avenida Libertador 1000', 'ADMIN'),

('123456785', 'Profesor', 'Duoc', 'profe@profesor.duoc.cl',
 '$2a$10$l5aD/giIfE7xNdyYtBTmleYvln.1nRsqiZ/wMrAmjdICCg1QpPWWu', '1985-07-22',
 'Región Metropolitana de Santiago', 'Providencia', 'Avenida Providencia 2500', 'ADMIN'),

('190110222', 'Rodrigo', 'Fuentes', 'vendedor@duoc.cl',
 '$2a$10$s9kFNOf8yPOQpnRHpzxKpOq0Li3alacJsMWu9wCTq4/twcwAszkDO', '1996-11-08',
 'Región Metropolitana de Santiago', 'Maipú', 'Calle Los Maestros 345', 'VENDEDOR'),

('159874567', 'Camila', 'Soto', 'cliente@gmail.com',
 '$2a$10$00w21Xt2YXRzd/TJt3au4u6On/IY0GdnED1jgEmL4.b5CRMrgyPxq', '1998-05-30',
 'Región Metropolitana de Santiago', 'Puente Alto', 'Pasaje Las Rosas 78', 'CLIENTE');
