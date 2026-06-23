CREATE TABLE estados_cita (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(50) NOT NULL
);

CREATE TABLE citas (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       paciente_id BIGINT NOT NULL,
                       doctor_id BIGINT NOT NULL,
                       horario_id BIGINT NOT NULL,
                       estado_id BIGINT NOT NULL,
                       fecha DATE NOT NULL,
                       motivo VARCHAR(255) NOT NULL,
                       CONSTRAINT fk_cita_estado FOREIGN KEY (estado_id) REFERENCES estados_cita(id)
);