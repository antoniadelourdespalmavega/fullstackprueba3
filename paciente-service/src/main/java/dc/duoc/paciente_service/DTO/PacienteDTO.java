package dc.duoc.paciente_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema; // 🆕 Importación para Swagger
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PacienteDTO {

    @Schema(description = "ID autogenerado por la base de datos", accessMode = Schema.AccessMode.READ_ONLY) // 🛡️ Oculta el ID al registrar en Swagger
    private Long id;

    @NotBlank(message = "El RUT es obligatorio")
    private String rut;

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotNull(message = "El ID del género del paciente es obligatorio")
    private Long pacienteGeneroId;

    @Min(value = 0, message = "La edad debe ser mayor o igual a 0")
    private Integer edad;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;
}