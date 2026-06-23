CREATE TABLE tipos_atencion (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE historiales (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             paciente_id BIGINT NOT NULL,
                             fecha DATE NOT NULL,
                             diagnostico VARCHAR(500) NOT NULL,
                             tratamiento VARCHAR(500) NOT NULL,
                             tipo_atencion_id BIGINT NOT NULL,
                             CONSTRAINT fk_historial_tipo_atencion FOREIGN KEY (tipo_atencion_id) REFERENCES tipos_atencion(id)
);