CREATE TABLE estados_pago (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE facturas (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          cita_id BIGINT NOT NULL,
                          monto DOUBLE NOT NULL,
                          estado_pago_id BIGINT NOT NULL,
                          fecha_emision DATE NOT NULL,
                          CONSTRAINT fk_factura_estado FOREIGN KEY (estado_pago_id) REFERENCES estados_pago(id)
);