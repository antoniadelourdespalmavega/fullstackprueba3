CREATE TABLE estados_horario (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE horarios (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          doctor_id BIGINT NOT NULL,
                          dia_semana VARCHAR(20) NOT NULL,
                          hora_inicio TIME NOT NULL,
                          hora_fin TIME NOT NULL,
                          estado_horario_id BIGINT NOT NULL,
                          CONSTRAINT fk_horario_estado FOREIGN KEY (estado_horario_id) REFERENCES estados_horario(id)
);