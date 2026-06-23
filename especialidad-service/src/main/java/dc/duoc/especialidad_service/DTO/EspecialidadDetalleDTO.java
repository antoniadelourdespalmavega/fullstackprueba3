package dc.duoc.especialidad_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspecialidadDetalleDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private String nombreCategoria;
}