package dc.duoc.especialidad_service.controller;

import dc.duoc.especialidad_service.DTO.EspecialidadDTO;
import dc.duoc.especialidad_service.DTO.EspecialidadDetalleDTO;
import dc.duoc.especialidad_service.mapper.EspecialidadMapper;
import dc.duoc.especialidad_service.model.Especialidad;
import dc.duoc.especialidad_service.service.EspecialidadService;
import dc.duoc.especialidad_service.exception.ErrorResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject; // 🎯 IMPORTANTE
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Gestión de Especialidades",
        description = "Operaciones disponibles para el mantenimiento del catálogo global de especialidades médicas"
)
@RestController
@RequestMapping("/api/v1/especialidades")
public class EspecialidadController {

    @Autowired
    private EspecialidadService especialidadService;

    @Autowired
    private EspecialidadMapper especialidadMapper;

    @Operation(
            summary = "Listar especialidades",
            description = "Obtiene todas las especialidades médicas configuradas en el sistema clínico de manera resumida y detallada."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidades listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = EspecialidadDetalleDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al recuperar el catálogo de especialidades.\", \"timestamp\": \"2026-06-25T23:00:00Z\" }")))
    })
    @GetMapping
    public ResponseEntity<List<EspecialidadDetalleDTO>> listar() {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarTodasDetalladas();
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Buscar especialidad por ID",
            description = "Obtiene los datos and configuraciones específicas de una especialidad clínica mediante su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EspecialidadDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"La especialidad médica con el ID especificado no existe.\", \"timestamp\": \"2026-06-25T23:01:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar la especialidad.\", \"timestamp\": \"2026-06-25T23:02:00Z\" }")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<EspecialidadDetalleDTO> buscarPorId(
            @Parameter(description = "ID único de la especialidad", example = "1")
            @PathVariable Long id) {
        EspecialidadDetalleDTO detalle = especialidadService.obtenerDetallePorId(id);
        return ResponseEntity.ok(detalle);
    }

    @Operation(
            summary = "Registrar nueva especialidad",
            description = "Agrega una nueva especialidad médica al catálogo general validando su estructura de entrada."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Especialidad creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Especialidad.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida o recurso duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Nombre de recurso duplicado\", \"message\": \"La especialidad 'Cardiología' ya se encuentra registrada en el catálogo.\", \"timestamp\": \"2026-06-25T23:03:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al intentar guardar la especialidad.\", \"timestamp\": \"2026-06-25T23:04:00Z\" }")))
    })
    @PostMapping
    public ResponseEntity<Especialidad> guardar(@Valid @RequestBody EspecialidadDTO dto) {
        Especialidad nueva = especialidadMapper.toEntity(dto);
        Especialidad guardada = especialidadService.guardarSeguro(nueva);
        return new ResponseEntity<>(guardada, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar especialidad por ID",
            description = "Modifica las descripciones o dependencias de una especialidad médica existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Especialidad.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"El campo nombre no puede estar vacío.\", \"timestamp\": \"2026-06-25T23:05:00Z\" }"))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se puede actualizar; la especialidad especificada no existe.\", \"timestamp\": \"2026-06-25T23:06:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al actualizar la especialidad.\", \"timestamp\": \"2026-06-25T23:07:00Z\" }")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<Especialidad> actualizar(
            @Parameter(description = "ID de la especialidad a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody EspecialidadDTO dto) {
        especialidadService.buscarPorIdSeguro(id);
        Especialidad existente = especialidadMapper.toEntity(dto);
        existente.setId(id);
        Especialidad actualizada = especialidadService.actualizar(existente);
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
            summary = "Eliminar especialidad por ID",
            description = "Elimina de forma física el registro de la especialidad del catálogo general."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Especialidad eliminada correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se puede eliminar; ID de especialidad inexistente.\", \"timestamp\": \"2026-06-25T23:08:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al purgar el registro de la especialidad.\", \"timestamp\": \"2026-06-25T23:09:00Z\" }")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la especialidad a eliminar", example = "1")
            @PathVariable Long id) {
        especialidadService.buscarPorIdSeguro(id);
        especialidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Filtrar especialidades por categoría ID",
            description = "Devuelve todas las especialidades asociadas a un identificador único de categoría médica."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = EspecialidadDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se registran especialidades asociadas a la categoría indicada.\", \"timestamp\": \"2026-06-25T23:10:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar especialidades por categoría.\", \"timestamp\": \"2026-06-25T23:11:00Z\" }")))
    })
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<EspecialidadDetalleDTO>> buscarPorCategoria(
            @Parameter(description = "ID de la categoría médica", example = "2")
            @PathVariable Long categoriaId) {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarPorCategoria(categoriaId);
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Filtrar por letra inicial (Índice A-Z)",
            description = "Obtiene las especialidades cuyo nombre comience con un carácter o texto específico (ej: 'C' para traer Cardiología, Cirugía)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = EspecialidadDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se encontraron especialidades que comiencen con la letra provista.\", \"timestamp\": \"2026-06-25T23:12:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar especialidades por inicial.\", \"timestamp\": \"2026-06-25T23:13:00Z\" }")))
    })
    @GetMapping("/inicial")
    public ResponseEntity<List<EspecialidadDetalleDTO>> buscarPorLetraInicial(
            @Parameter(description = "Letra o texto inicial", example = "C")
            @RequestParam String letra) {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarPorLetraInicial(letra);
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Listar especialidades ordenadas alfabéticamente",
            description = "Obtiene todo el catálogo completo ordenado de forma ascendente (de la A a la Z)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidades listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = EspecialidadDetalleDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al ordenar alfabéticamente el catálogo.\", \"timestamp\": \"2026-06-25T23:14:00Z\" }")))
    })
    @GetMapping("/ordenado")
    public ResponseEntity<List<EspecialidadDetalleDTO>> listarOrdenadas() {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarOrdenadasAlfabeticamente();
        return ResponseEntity.ok(lista);
    }
}