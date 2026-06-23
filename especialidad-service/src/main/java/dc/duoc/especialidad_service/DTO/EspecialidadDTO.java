package dc.duoc.especialidad_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema; // 🆕 Importación añadida
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspecialidadDTO {

    // 🔄 Configurado como Solo Lectura para ocultarlo en la caja de pruebas POST de Swagger
    @Schema(description = "ID autonumérico generado automáticamente por la base de datos", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre de la especialidad no puede estar vacío")
    private String nombre;

    @Size(max = 255, message = "La descripción no puede tener más de 255 caracteres")
    private String descripcion;

    @NotNull(message = "El ID de la categoría es obligatorio")
    private Long categoriaId;
}