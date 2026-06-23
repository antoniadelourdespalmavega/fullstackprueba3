-- Inicializamos el catálogo del nano-servicio interno
INSERT INTO tipos_atencion (nombre) VALUES ('CONSULTA_GENERAL');     -- ID: 1
INSERT INTO tipos_atencion (nombre) VALUES ('CONTROL_RUTINA');        -- ID: 2
INSERT INTO tipos_atencion (nombre) VALUES ('URGENCIA_MEDICA');       -- ID: 3

-- Insertamos los datos de prueba
INSERT INTO historiales (paciente_id, fecha, diagnostico, tratamiento, tipo_atencion_id)
VALUES
    (1, '2026-06-10', 'Hipertensión arterial controlada.', 'Seguir tomando Losartán 50mg cada 12 horas.', 2),
    (2, '2026-06-12', 'Gripe severa con compromiso respiratorio leve.', 'Paracetamol 1g cada 8 horas y reposo por 3 días.', 1),
    (3, '2026-06-13', 'Migraña crónica en estudio.', 'Iniciar tratamiento preventivo con Propranolol.', 1),
    (4, '2026-06-14', 'Diabetes Tipo 2 en rangos iniciales.', 'Metformina 850mg diario y ajuste de dieta estricta.', 2),
    (5, '2026-06-15', 'Esguince de tobillo Grado 2.', 'Inmovilización parcial, Ibuprofeno 400mg y kinesiología.', 3),
    (6, '2026-06-16', 'Soplo cardíaco benigno detectado.', 'Monitoreo anual sin restricción de actividad física.', 1);