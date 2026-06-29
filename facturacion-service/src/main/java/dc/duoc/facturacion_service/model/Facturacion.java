package dc.duoc.facturacion_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "facturas")
public class Facturacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cita_id", nullable = false)
    private Long citaId;

    @Column(nullable = false)
    private Double monto;

    @Column(name = "estado_pago_id", nullable = false)
    private Long estadoPagoId;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;
}