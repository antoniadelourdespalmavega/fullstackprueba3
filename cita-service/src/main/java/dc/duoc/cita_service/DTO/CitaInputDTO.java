package dc.duoc.cita_service.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaInputDTO {

    @NotNull(message = "El ID del paciente no puede ser nulo") // [cite: 28]
    private Long pacienteId; // [cite: 28]

    @NotNull(message = "El ID del doctor no puede ser nulo") // [cite: 29]
    private Long doctorId; // [cite: 29]

    @NotNull(message = "El ID del horario no puede ser nulo") // [cite: 30]
    private Long horarioId; // [cite: 30]

    @NotNull(message = "El ID del estado no puede ser nulo")
    private Long estadoId;   // <- Cambiado de String a Long para el nano-servicio

    @NotNull(message = "La fecha no puede ser nula") // [cite: 31]
    private LocalDate fecha; // [cite: 31]

    @NotBlank(message = "El motivo no puede estar vacío") // [cite: 32]
    @Size(max = 255, message = "El motivo no puede tener más de 255 caracteres") // [cite: 32]
    private String motivo; // [cite: 32]
}