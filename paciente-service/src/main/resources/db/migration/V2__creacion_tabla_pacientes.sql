-- Inicializamos el catálogo normalizado del nano-servicio interno
INSERT INTO paciente_generos (nombre) VALUES ('MASCULINO'); -- ID: 1
INSERT INTO paciente_generos (nombre) VALUES ('FEMENINO');  -- ID: 2
INSERT INTO paciente_generos (nombre) VALUES ('OTROS');     -- ID: 3

-- Insertamos registros iniciales vinculados
INSERT INTO pacientes (rut, nombres, apellidos, paciente_genero_id, edad, telefono)
VALUES
    ('11111111-1', 'Esteban', 'Marín', 1, 28, '+56912345678'),
    ('22222222-2', 'María', 'Donoso', 2, 34, '+56987654321'),
    ('33333333-3', 'Juan', 'Pérez', 1, 45, '+56955544433'),
    ('44444444-4', 'Ana', 'Sanhueza', 2, 19, '+56922211100'),
    ('55555555-5', 'Roberto', 'Araya', 1, 62, '+56977788899'),
    ('66666666-6', 'Camila', 'Rojas', 2, 25, '+56944455566');