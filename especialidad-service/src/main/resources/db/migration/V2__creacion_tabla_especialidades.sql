-- Poblamos el catálogo de nuestro nano-servicio
INSERT INTO categorias_especialidad (nombre) VALUES ('MEDICINA GENERAL Y PREVENTIVA');   -- ID: 1
INSERT INTO categorias_especialidad (nombre) VALUES ('PROCEDIMIENTOS QUIRÚRGICOS');     -- ID: 2
INSERT INTO categorias_especialidad (nombre) VALUES ('ALTA COMPLEJIDAD Y SUBESPECIALIDAD'); -- ID: 3


INSERT INTO especialidades (nombre, descripcion, categoria_id)
VALUES
    ('Pediatría', 'Atención médica integral para bebés, niños y adolescentes.', 1),
    ('Cirugía Cardiovascular', 'Procedimientos quirúrgicos del corazón y vasos sanguíneos.', 2),
    ('Neurología Infantil', 'Subespecialidad dedicada a trastornos del sistema nervioso en menores.', 3),
    ('Medicina Interna', 'Atención integral del adulto, diagnóstico y tratamientos no quirúrgicos.', 1),
    ('Traumatología', 'Evaluación y tratamiento de lesiones del aparato locomotor y óseo.', 2),
    ('Cardiología Adulto', 'Estudio, diagnóstico y tratamiento de enfermedades del corazón en adultos.', 3);