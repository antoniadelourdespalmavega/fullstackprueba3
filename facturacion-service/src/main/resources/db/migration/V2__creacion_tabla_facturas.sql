INSERT INTO estados_pago (nombre) VALUES ('PENDIENTE'); -- ID: 1
INSERT INTO estados_pago (nombre) VALUES ('PAGADO');    -- ID: 2
INSERT INTO estados_pago (nombre) VALUES ('ANULADO');   -- ID: 3

INSERT INTO facturas (cita_id, monto, estado_pago_id, fecha_emision)
VALUES
    (1, 45000.0, 2, '2026-06-15'),
    (2, 25000.0, 1, '2026-06-16'),
    (3, 60000.0, 2, '2026-06-17'),
    (4, 35000.0, 1, '2026-06-18'),
    (5, 40000.0, 3, '2026-06-19'),
    (6, 75000.0, 2, '2026-06-20');