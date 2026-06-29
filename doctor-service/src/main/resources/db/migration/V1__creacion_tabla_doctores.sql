CREATE TABLE estados_doctor (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                nombre VARCHAR(50) NOT NULL
);

CREATE TABLE doctores (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          nombres VARCHAR(100) NOT NULL,
                          apellidos VARCHAR(100) NOT NULL,
                          especialidad_id BIGINT NOT NULL,
                          telefono VARCHAR(20) NOT NULL,
                          correo VARCHAR(100) NOT NULL,
                          numero_colegiado VARCHAR(50) NOT NULL UNIQUE,
                          estado_doctor_id BIGINT NOT NULL,
                          CONSTRAINT fk_doctor_estado FOREIGN KEY (estado_doctor_id) REFERENCES estados_doctor(id)
);