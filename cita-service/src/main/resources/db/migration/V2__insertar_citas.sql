-- 1. Poblamos el nano-servicio con los estados base (ID 1 e ID 2 automáticamente)
INSERT INTO estados_cita (nombre) VALUES ('PENDIENTE');   -- ID: 1
INSERT INTO estados_cita (nombre) VALUES ('CONFIRMADO');  -- ID: 2
INSERT INTO estados_cita (nombre) VALUES ('CANCELADA');   -- ID: 3

-- 2. Insertamos las citas de prueba reemplazando las palabras por sus respectivos IDs numéricos
INSERT INTO citas (paciente_id, doctor_id, horario_id, estado_id, fecha, motivo)
VALUES
    (1, 1, 1, 1, '2026-05-07', 'Dolor de cabeza'),
    (2, 2, 2, 2, '2026-05-08', 'Control general'),
    (2, 1, 3, 1, '2026-05-09', 'Dolor de espalda'),
    (4, 4, 4, 2, '2026-05-10', 'Chequeo general medicina interna'),
    (5, 5, 5, 3, '2026-05-11', 'Consulta por dolor de rodilla'),
    (6, 6, 6, 2, '2026-05-12', 'Arritmia esporádica');