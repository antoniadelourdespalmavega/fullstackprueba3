package dc.duoc.historial_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema; // 🆕 Importación para Swagger
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HistorialDTO {

    @Schema(description = "ID autogenerado por la base de datos", accessMode = Schema.AccessMode.READ_ONLY) // 🛡️ Oculta el ID al registrar
    private Long id;

    @NotNull(message = "El ID del paciente es obligatorio")
    private Long pacienteId;

    private LocalDate fecha;

    @NotBlank(message = "El diagnóstico no puede estar vacío")
    private String diagnostico;

    @NotBlank(message = "El tratamiento no puede estar vacío")
    private String tratamiento;

    @NotNull(message = "El ID del tipo de atención es obligatorio")
    private Long tipoAtencionId;
}