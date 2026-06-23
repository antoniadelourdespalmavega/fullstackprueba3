CREATE TABLE tipos_receta (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE recetas (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         paciente_id BIGINT NOT NULL,
                         doctor_id BIGINT NOT NULL,
                         medicamento VARCHAR(250) NOT NULL,
                         dosificacion VARCHAR(250) NOT NULL,
                         fecha DATE NOT NULL,
                         tipo_receta_id BIGINT NOT NULL,
                         CONSTRAINT fk_receta_tipo_receta FOREIGN KEY (tipo_receta_id) REFERENCES tipos_receta(id)
);