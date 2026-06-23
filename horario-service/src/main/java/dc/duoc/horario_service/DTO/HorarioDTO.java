package dc.duoc.horario_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HorarioDTO {

    @Schema(description = "ID autogenerado por la base de datos", accessMode = Schema.AccessMode.READ_ONLY) // 🛡️ Oculta el ID al registrar en Swagger
    private Long id;

    @NotNull(message = "El ID del doctor es obligatorio")
    private Long doctorId;

    @NotBlank(message = "El día de la semana es obligatorio")
    private String diaSemana;

    @NotNull(message = "La fecha no puede estar vacía")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio no puede estar vacía")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin no puede estar vacía")
    private LocalTime horaFin;

    @NotNull(message = "El ID del estado del horario es obligatorio")
    private Long estadoHorarioId;
}