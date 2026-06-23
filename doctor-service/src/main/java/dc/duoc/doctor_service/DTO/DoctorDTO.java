package dc.duoc.doctor_service.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDTO {

    @Schema(description = "ID autonumérico generado automáticamente por la base de datos", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 100, message = "El nombre no puede tener más de 100 caracteres")
    private String nombres;

    @NotBlank(message = "El apellido no puede estar vacío")
    @Size(max = 100, message = "El apellido no puede tener más de 100 caracteres")
    private String apellidos;

    @NotNull(message = "La especialidad no puede ser nula")
    @Min(value = 1, message = "El ID de la especialidad debe ser un identificador válido mayor a 0")
    private Long especialidadId;

    @NotBlank(message = "El teléfono no puede estar vacío")
    @Size(max = 20, message = "El teléfono no puede tener más de 20 caracteres")
    private String telefono;

    @NotBlank(message = "El correo no puede estar vacío")
    private String correo;

    @NotBlank(message = "El número de colegiado es obligatorio")
    @Size(max = 50, message = "El número de colegiado no puede tener más de 50 caracteres")
    private String numeroColegiado;

    @NotNull(message = "El ID del estado del doctor es obligatorio")
    @Min(value = 1, message = "El ID del estado debe ser válido mayor a 0")
    private Long estadoDoctorId;
}