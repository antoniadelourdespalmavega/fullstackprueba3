package dc.duoc.receta_service.controller;

import dc.duoc.receta_service.DTO.RecetaDTO;
import dc.duoc.receta_service.DTO.RecetaDetalleDTO;
import dc.duoc.receta_service.exception.ErrorResponse;
import dc.duoc.receta_service.service.RecetaService;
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
        name = "Recetas Médicas",
        description = "Operaciones disponibles para la emisión, consulta y control de recetas de medicamentos"
)
@RestController
@RequestMapping("/api/v1/recetas")
public class RecetaController {

    @Autowired
    private RecetaService recetaService;

    @Operation(
            summary = "Listar todas las recetas",
            description = "Obtiene el historial global de recetas emitidas de forma detallada con datos de pacientes y doctores."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recetas listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RecetaDetalleDTO.class)))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"No se pudieron cargar los datos de pacientes/médicos asociados a las recetas.\", \"timestamp\": \"2026-06-25T23:10:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al recuperar el listado global de recetas.\", \"timestamp\": \"2026-06-25T23:10:01Z\" }")))
    })
    @GetMapping
    public ResponseEntity<List<RecetaDetalleDTO>> listar() {
        return ResponseEntity.ok(recetaService.listarDetalladasSeguro());
    }

    @Operation(
            summary = "Buscar receta por ID",
            description = "Obtiene la información detallada de una receta médica específica a través de su ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Receta encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecetaDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"La receta con el ID solicitado no existe.\", \"timestamp\": \"2026-06-25T23:10:02Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla en la comunicación con el módulo remoto clínico.\", \"timestamp\": \"2026-06-25T23:10:03Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar la prescripción.\", \"timestamp\": \"2026-06-25T23:10:04Z\" }")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<RecetaDetalleDTO> buscarPorId(
            @Parameter(description = "ID de la receta", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(recetaService.obtenerRecetaDetalladaSeguro(id));
    }

    @Operation(
            summary = "Emitir una nueva receta",
            description = "Registra una prescripción médica vinculando a un doctor y a un paciente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Receta creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecetaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"El campo 'medicamento' o la dosis no puede estar vacío.\", \"timestamp\": \"2026-06-25T23:10:05Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"No se pudo verificar la existencia del paciente/médico debido a una desconexión remota.\", \"timestamp\": \"2026-06-25T23:10:06Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al persistir la receta médica.\", \"timestamp\": \"2026-06-25T23:10:07Z\" }")))
    })
    @PostMapping
    public ResponseEntity<RecetaDTO> guardar(@Valid @RequestBody RecetaDTO dto) {
        return new ResponseEntity<>(recetaService.guardarSeguro(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar receta existente",
            description = "Modifica los componentes, medicamentos o vigencia de una receta específica."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Receta actualizada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecetaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"La fecha de vigencia provista no es válida.\", \"timestamp\": \"2026-06-25T23:10:08Z\" }"))),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"No se puede modificar una receta inexistente.\", \"timestamp\": \"2026-06-25T23:10:09Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla temporal al validar cambios con dependencias externas.\", \"timestamp\": \"2026-06-25T23:10:10Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al actualizar la receta.\", \"timestamp\": \"2026-06-25T23:10:11Z\" }")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<RecetaDTO> actualizar(
            @Parameter(description = "ID de la receta a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody RecetaDTO dto) {
        return ResponseEntity.ok(recetaService.actualizarSeguro(id, dto));
    }

    @Operation(
            summary = "Anular o eliminar una receta",
            description = "Remueve una receta del sistema mediante su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Receta eliminada correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"El registro seleccionado para eliminar ya no existe.\", \"timestamp\": \"2026-06-25T23:10:12Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al purgar la receta del sistema.\", \"timestamp\": \"2026-06-25T23:10:13Z\" }")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        recetaService.eliminarSeguro(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Filtrar recetas por Paciente",
            description = "Recupera todas las prescripciones emitidas a favor de un paciente específico de manera detallada."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recetas del paciente encontradas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RecetaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"No se registran recetas asociadas al paciente indicado.\", \"timestamp\": \"2026-06-25T23:10:14Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Incapacidad de resolver los datos demográficos del paciente por desconexión.\", \"timestamp\": \"2026-06-25T23:10:15Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar recetas por paciente.\", \"timestamp\": \"2026-06-25T23:10:16Z\" }")))
    })
    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<RecetaDetalleDTO>> buscarPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(recetaService.listarPorPaciente(pacienteId));
    }

    @Operation(
            summary = "Filtrar recetas por Doctor",
            description = "Recupera todas las prescripciones prescritas por un doctor específico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recetas del doctor encontradas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RecetaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"El facultativo médico no registra prescripciones emitidas.\", \"timestamp\": \"2026-06-25T23:10:17Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Servicio de Doctores fuera de línea.\", \"timestamp\": \"2026-06-25T23:10:18Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar recetas por profesional.\", \"timestamp\": \"2026-06-25T23:10:19Z\" }")))
    })
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<RecetaDetalleDTO>> buscarPorDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(recetaService.listarPorDoctor(doctorId));
    }

    @Operation(
            summary = "Buscar recetas por medicamento",
            description = "Realiza una búsqueda avanzada por coincidencia parcial o total del nombre de un fármaco."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recetas encontradas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RecetaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Receta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Receta no encontrada\", \"message\": \"Ningún registro médico coincide con el fármaco consultado.\", \"timestamp\": \"2026-06-25T23:10:20Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla en la resolución externa del catálogo de fármacos federado.\", \"timestamp\": \"2026-06-25T23:10:21Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar por palabra clave de medicamento.\", \"timestamp\": \"2026-06-25T23:10:22Z\" }")))
    })
    @GetMapping("/buscar/medicamento")
    public ResponseEntity<List<RecetaDetalleDTO>> buscarPorMedicamento(
            @Parameter(description = "Nombre o palabra clave del medicamento", example = "Paracetamol")
            @RequestParam String q) {
        return ResponseEntity.ok(recetaService.buscarPorMedicamento(q));
    }

    @Operation(
            summary = "Listar recetas anuales",
            description = "Obtiene las recetas correspondientes exclusivamente al año en curso."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recetas anuales listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RecetaDetalleDTO.class)))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Error al conectar con la API de sincronización de períodos.\", \"timestamp\": \"2026-06-25T23:10:23Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al segmentar el reporte anual.\", \"timestamp\": \"2026-06-25T23:10:24Z\" }")))
    })
    @GetMapping("/anuales")
    public ResponseEntity<List<RecetaDetalleDTO>> listarAnuales() {
        return ResponseEntity.ok(recetaService.listarRecetasAnuales());
    }
}