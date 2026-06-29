package dc.duoc.facturacion_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FacturacionDetalleDTO {
    private Long id;
    private Long citaId;
    private Double monto;
    private String estadoPago;
    private LocalDate fechaEmision;
}