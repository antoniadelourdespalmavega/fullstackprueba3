INSERT INTO estados_horario (nombre) VALUES ('DISPONIBLE');                 -- ID: 1
INSERT INTO estados_horario (nombre) VALUES ('RESERVADO');                  -- ID: 2
INSERT INTO estados_horario (nombre) VALUES ('BLOQUEADO_ADMINISTRATIVO');   -- ID: 3

INSERT INTO horarios (doctor_id, dia_semana, hora_inicio, hora_fin, estado_horario_id)
VALUES
    (1, 'Lunes', '09:00:00', '10:00:00', 1),
    (1, 'Lunes', '10:00:00', '11:00:00', 2),
    (2, 'Martes', '15:00:00', '16:00:00', 3),
    (3, 'Miércoles', '11:30:00', '12:30:00', 3),
    (4, 'Jueves', '08:30:00', '09:30:00', 1),
    (5, 'Viernes', '16:00:00', '17:00:00', 2);