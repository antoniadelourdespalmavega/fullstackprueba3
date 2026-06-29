package dc.duoc.cita_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaDetalleDTO {
    private Long idCita;
    private LocalDate fecha;
    private String estado;
    private String motivo;


    private String nombrePaciente;
    private String nombreDoctor;
    private String detalleHorario;
}