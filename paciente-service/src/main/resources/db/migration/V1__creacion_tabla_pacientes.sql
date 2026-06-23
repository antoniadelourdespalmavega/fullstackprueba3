CREATE TABLE paciente_generos (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE pacientes (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           rut VARCHAR(20) NOT NULL UNIQUE,
                           nombres VARCHAR(100) NOT NULL,
                           apellidos VARCHAR(100) NOT NULL,
                           paciente_genero_id BIGINT NOT NULL,
                           edad INT NOT NULL,
                           telefono VARCHAR(20) NOT NULL,
                           CONSTRAINT fk_paciente_genero FOREIGN KEY (paciente_genero_id) REFERENCES paciente_generos(id)
);