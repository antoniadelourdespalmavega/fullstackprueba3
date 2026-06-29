package dc.duoc.cita_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CitaDTO {

    @Schema(description = "ID autonumérico generado automáticamente por la base de datos", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "La fecha de la cita no puede ser nula")
    @FutureOrPresent(message = "La fecha de la cita debe ser hoy o una fecha futura")
    private LocalDate fecha;

    @NotBlank(message = "El motivo de la cita no puede estar vacío")
    @Size(max = 255, message = "El motivo no puede exceder los 255 caracteres")
    private String motivo;

    @NotNull(message = "El ID del paciente es obligatorio")
    private Long pacienteId;

    @NotNull(message = "El ID del doctor es obligatorio")
    private Long doctorId;

    @NotNull(message = "El ID del horario es obligatorio")
    private Long horarioId;

    @NotNull(message = "El ID del estado de la cita es obligatorio")
    private Long estadoId;
}