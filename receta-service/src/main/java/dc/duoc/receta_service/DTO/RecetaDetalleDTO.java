package dc.duoc.receta_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecetaDetalleDTO {
    private Long id;
    private Long pacienteId;
    private String nombrePaciente;
    private Long doctorId;
    private String nombreDoctor;
    private String medicamento;
    private String dosificacion;
    private LocalDate fecha;
    private String tipoReceta;
}