package dc.duoc.historial_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HistorialDetalleDTO {
    private Long id;
    private Long pacienteId;
    private String nombrePaciente;
    private LocalDate fecha;
    private String diagnostico;
    private String tratamiento;
    private String tipoAtencion;
}