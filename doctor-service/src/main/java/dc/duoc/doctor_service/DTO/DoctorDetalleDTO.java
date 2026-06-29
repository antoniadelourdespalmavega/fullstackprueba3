package dc.duoc.doctor_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDetalleDTO {
    private Long id;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;
    private String numeroColegiado;
    private String nombreEspecialidad;
    private String estadoDoctor;
}