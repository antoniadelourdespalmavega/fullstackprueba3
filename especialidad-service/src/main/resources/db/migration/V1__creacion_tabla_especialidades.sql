CREATE TABLE categorias_especialidad (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         nombre VARCHAR(100) NOT NULL
);

CREATE TABLE especialidades (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                nombre VARCHAR(100) NOT NULL UNIQUE,
                                descripcion VARCHAR(255) NOT NULL,
                                categoria_id BIGINT NOT NULL,
                                CONSTRAINT fk_especialidad_categoria FOREIGN KEY (categoria_id) REFERENCES categorias_especialidad(id)
);