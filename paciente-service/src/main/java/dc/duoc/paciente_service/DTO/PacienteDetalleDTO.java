package dc.duoc.paciente_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PacienteDetalleDTO {
    private Long id;
    private String rut;
    private String nombres;
    private String apellidos;
    private String genero;
    private Integer edad;
    private String telefono;
}