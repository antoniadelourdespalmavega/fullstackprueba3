INSERT INTO estados_doctor (nombre) VALUES ('ACTIVO');            -- ID: 1
INSERT INTO estados_doctor (nombre) VALUES ('LICENCIA_MEDICA');   -- ID: 2
INSERT INTO estados_doctor (nombre) VALUES ('VACACIONES');        -- ID: 3

INSERT INTO doctores (nombres, apellidos, especialidad_id, telefono, correo, numero_colegiado, estado_doctor_id)
VALUES
    ('Alejandro', 'Silva', 1, '+56911111111', 'silva@clinica.cl', 'COL-9921', 1), -- ACTIVO
    ('Beatriz', 'Mendoza', 2, '+56922222222', 'mendoza@clinica.cl', 'COL-4412', 1), -- ACTIVO
    ('Carlos', 'González', 1, '+56933333333', 'gonzalez@clinica.cl', 'COL-5561', 2), -- LICENCIA_MEDICA
    ('Diana', 'Morales', 4, '+56944444444', 'morales@clinica.cl', 'COL-7788', 1),
    ('Eduardo', 'Fuentes', 5, '+56955555555', 'fuentes@clinica.cl', 'COL-1122', 3),
    ('Fernanda', 'Ríos', 6, '+56966666666', 'rios@clinica.cl', 'COL-3344', 1);