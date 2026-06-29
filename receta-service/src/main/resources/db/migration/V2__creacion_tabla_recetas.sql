-- Inicializamos el catálogo normalizado del nano-servicio interno
INSERT INTO tipos_receta (nombre) VALUES ('RECETA_SIMPLE');   -- ID: 1
INSERT INTO tipos_receta (nombre) VALUES ('RECETA_RETENIDA'); -- ID: 2
INSERT INTO tipos_receta (nombre) VALUES ('RECETA_CHEQUE');   -- ID: 3

-- Insertamos registros iniciales vinculados
INSERT INTO recetas (paciente_id, doctor_id, medicamento, dosificacion, fecha, tipo_receta_id)
VALUES
    (1, 1, 'Paracetamol 500mg', '1 tableta cada 8 horas por 3 días', '2026-06-17', 1),
    (2, 1, 'Clonazepam 2mg', '1/4 de tableta antes de dormir', '2026-06-17', 2),
    (3, 3, 'Amoxicilina 500mg', '1 cápsula cada 8 horas por 7 días consecutivos', '2026-06-19', 1),
    (4, 4, 'Losartán Potassium 50mg', 'Tomar una dosis fija cada mañana', '2026-06-20', 1),
    (5, 5, 'Tramadol Clorhidrato 50mg', '1 cápsula en caso de dolor agudo severo', '2026-06-21', 2),
    (6, 6, 'Metformina Clorhidrato 850mg', '1 comprimido con la cena principal', '2026-06-22', 1);