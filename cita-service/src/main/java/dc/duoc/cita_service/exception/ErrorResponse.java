package dc.duoc.cita_service.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Estructura estándar para respuestas de error devueltas por el servidor")
public class ErrorResponse {

    @Schema(description = "Código de estado HTTP", example = "404")
    private int status;

    @Schema(description = "Categoría o título genérico del error", example = "Recurso no encontrado")
    private String error;

    // 🔄 Cambiado de 'mensaje' a 'message' para alinearse con los estándares de Jackson y OpenAPI
    @Schema(description = "Mensaje explícito detallando la causa exacta de la excepción", example = "La cita médica con el ID 99 no existe.")
    private String message;

    // 🔄 Cambiado de 'fechaHora' a 'timestamp' para compatibilidad automática de formatos JSON
    @Schema(description = "Fecha y hora exacta del incidente en el servidor")
    private LocalDateTime timestamp;
}
