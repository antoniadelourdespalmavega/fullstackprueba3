package dc.duoc.historial_service.controller;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.DTO.HistorialDetalleDTO;
import dc.duoc.historial_service.exception.ErrorResponse;
import dc.duoc.historial_service.service.HistorialService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject; // 🎯 IMPORTANTE
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Historiales Clínicos",
        description = "Operaciones disponibles para la gestión del historial clínico de los pacientes"
)
@RestController
@RequestMapping("api/v1/historiales")
public class HistorialController {

    @Autowired
    private HistorialService historialService;

    @Operation(
            summary = "Listar historiales clínicos",
            description = "Obtiene el listado completo de los registros clínicos detallados en el sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historiales listados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla de comunicación con el servicio remoto de Pacientes al listar.\", \"timestamp\": \"2026-06-25T23:59:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al recuperar el listado de historiales.\", \"timestamp\": \"2026-06-25T23:59:01Z\" }")))
    })
    @GetMapping
    public ResponseEntity<List<HistorialDetalleDTO>> listar() {
        List<HistorialDetalleDTO> historiales = historialService.listarDetallados();
        return ResponseEntity.ok(historiales);
    }

    @Operation(
            summary = "Buscar historial por ID",
            description = "Obtiene un registro clínico específico con detalles e información federada del paciente mediante su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"El registro de historial con el ID solicitado no existe.\", \"timestamp\": \"2026-06-25T23:59:02Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"El microservicio de Pacientes se encuentra fuera de línea.\", \"timestamp\": \"2026-06-25T23:59:03Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al procesar la ficha clínica.\", \"timestamp\": \"2026-06-25T23:59:04Z\" }")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<HistorialDetalleDTO> buscarPorId(
            @Parameter(description = "ID del historial clínico", example = "1")
            @PathVariable Long id) {
        HistorialDetalleDTO historial = historialService.obtenerHistorialDetalladoSeguro(id);
        return ResponseEntity.ok(historial);
    }

    @Operation(
            summary = "Crear historial clínico",
            description = "Registra un nuevo antecedente en el historial clínico del sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Historial clínico creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"El campo 'diagnostico' es obligatorio.\", \"timestamp\": \"2026-06-25T23:59:05Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al persistir el historial.\", \"timestamp\": \"2026-06-25T23:59:06Z\" }")))
    })
    @PostMapping
    public ResponseEntity<HistorialDTO> guardar(@Valid @RequestBody HistorialDTO dto) {
        HistorialDTO nuevoHistorial = historialService.guardarSeguro(dto);
        return new ResponseEntity<>(nuevoHistorial, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar historial clínico",
            description = "Modifica los datos de un registro clínico existente según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"El formato del DTO de entrada es incorrecto.\", \"timestamp\": \"2026-06-25T23:59:07Z\" }"))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"No se puede actualizar un registro de historial inexistente.\", \"timestamp\": \"2026-06-25T23:59:08Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al actualizar el registro médico.\", \"timestamp\": \"2026-06-25T23:59:09Z\" }")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<HistorialDTO> actualizar(
            @Parameter(description = "ID del historial clínico a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody HistorialDTO dto) {
        HistorialDTO actualizado = historialService.actualizarSeguro(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @Operation(
            summary = "Eliminar historial clínico",
            description = "Elimina físicamente un registro del historial clínico según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Historial clínico eliminado correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"El ID provisto no coincide con ningún historial activo.\", \"timestamp\": \"2026-06-25T23:59:10Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al purgar el historial del sistema.\", \"timestamp\": \"2026-06-25T23:59:11Z\" }")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        historialService.eliminarSeguro(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar historiales por Paciente ID",
            description = "Filtra y obtiene todos los registros clínicos asociados a un paciente específico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"No se registran antecedentes clínicos para el paciente especificado.\", \"timestamp\": \"2026-06-25T23:59:12Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"API remota de gestión de pacientes fuera de línea.\", \"timestamp\": \"2026-06-25T23:59:13Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar por ID de paciente.\", \"timestamp\": \"2026-06-25T23:59:14Z\" }")))
    })
    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<HistorialDetalleDTO>> buscarPorPaciente(
            @Parameter(description = "ID del paciente", example = "1")
            @PathVariable Long pacienteId) {
        List<HistorialDetalleDTO> historiales = historialService.buscarPorPacienteId(pacienteId);
        return ResponseEntity.ok(historiales);
    }

    @Operation(
            summary = "Buscar por coincidencia en Diagnóstico",
            description = "Realiza una búsqueda avanzada filtrando por coincidencia de texto dentro del diagnóstico del registro clínico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"Ningún registro clínico coincide con el término de diagnóstico provisto.\", \"timestamp\": \"2026-06-25T23:59:15Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla en cascada al resolver datos del paciente en el filtro de diagnóstico.\", \"timestamp\": \"2026-06-25T23:59:16Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al ejecutar la búsqueda semántica de diagnóstico.\", \"timestamp\": \"2026-06-25T23:59:17Z\" }")))
    })
    @GetMapping("/buscar/diagnostico")
    public ResponseEntity<List<HistorialDetalleDTO>> buscarPorDiagnostico(
            @Parameter(description = "Texto parcial o palabra clave del diagnóstico", example = "Gripe")
            @RequestParam String q) {
        List<List<HistorialDetalleDTO>> resultados = List.of(historialService.buscarPorDiagnostico(q));
        return ResponseEntity.ok(resultados.get(0));
    }

    @Operation(
            summary = "Buscar por coincidencia en Tratamiento",
            description = "Realiza una búsqueda avanzada filtrando por coincidencia de texto dentro del tratamiento del registro clínico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"No se registran tratamientos que coincidan con la búsqueda.\", \"timestamp\": \"2026-06-25T23:59:18Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla de enlace externo en la resolución del tratamiento.\", \"timestamp\": \"2026-06-25T23:59:19Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar por palabra clave de tratamiento.\", \"timestamp\": \"2026-06-25T23:59:20Z\" }")))
    })
    @GetMapping("/buscar/tratamiento")
    public ResponseEntity<List<HistorialDetalleDTO>> buscarPorTratamiento(
            @Parameter(description = "Texto parcial o palabra clave del tratamiento", example = "Paracetamol")
            @RequestParam String t) {
        List<HistorialDetalleDTO> resultados = historialService.buscarPorTratamientoCritico(t);
        return ResponseEntity.ok(resultados);
    }

    @Operation(
            summary = "Buscar por Tipo de Atención ID",
            description = "Filtra y devuelve todos los registros médicos pertenecientes a una categoría o tipo de atención específica."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Historial clínico no encontrado\", \"message\": \"No existen registros bajo el ID de tipo de atención provisto.\", \"timestamp\": \"2026-06-25T23:59:21Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"El core externo de tipos de atención no responde.\", \"timestamp\": \"2026-06-25T23:59:22Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al procesar el filtro de atención.\", \"timestamp\": \"2026-06-25T23:59:23Z\" }")))
    })
    @GetMapping("/tipo-atencion/{tipoAtencionId}")
    public ResponseEntity<List<HistorialDetalleDTO>> buscarPorTipoAtencion(
            @Parameter(description = "ID del tipo de atención médica", example = "2")
            @PathVariable Long tipoAtencionId) {
        List<HistorialDetalleDTO> resultados = historialService.buscarPorTipoAtencionId(tipoAtencionId);
        return ResponseEntity.ok(resultados);
    }
}