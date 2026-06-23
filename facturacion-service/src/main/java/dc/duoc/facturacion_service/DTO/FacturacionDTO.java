package dc.duoc.facturacion_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FacturacionDTO implements Serializable {

    @Schema(description = "ID autoincrementable de la factura", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID de la cita es obligatorio")
    private Long citaId;

    @NotNull(message = "El monto no puede ser nulo")
    @PositiveOrZero(message = "El monto no puede ser negativo")
    private Double monto;

    @NotNull(message = "El ID del estado de pago es obligatorio")
    private Long estadoPagoId;

    private LocalDate fechaEmision;
}