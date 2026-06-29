package dc.duoc.horario_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HorarioDetalleDTO {
    private Long id;
    private Long doctorId;
    private String nombreDoctor;
    private String diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String disponibilidad;
}