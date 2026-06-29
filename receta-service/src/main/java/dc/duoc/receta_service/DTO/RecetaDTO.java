package dc.duoc.receta_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecetaDTO {

    @Schema(description = "ID autogenerado por la base de datos", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "El ID del paciente es obligatorio")
    private Long pacienteId;

    @NotNull(message = "El ID del doctor es obligatorio")
    private Long doctorId;

    @NotBlank(message = "El medicamento es obligatorio")
    private String medicamento;

    @NotBlank(message = "La dosificación es obligatoria") // 🆕 AGREGADO: Ahora el Mapper encontrará el método getDosificacion() y setDosificacion()
    private String dosificacion;

    @NotNull(message = "El ID del tipo de receta es obligatorio")
    private Long tipoRecetaId;

    @Schema(description = "Fecha de registro de la receta", example = "2026-06-22")
    private LocalDate fecha; // 🔄 CORREGIDO: Se cambió de 'fechaEmision' a 'fecha' para coincidir con dto.getFecha() de tu Service
}