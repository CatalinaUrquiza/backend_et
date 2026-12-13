-- El cupon que ya usaba la tienda: 10% de descuento.
-- La regla de "no hay descuento sobre descuento" no se guarda aqui: es logica
-- del negocio y vive en ServicioCupon.

INSERT INTO cupones (codigo, porcentaje) VALUES
    ('MAESTRO10', 10);
