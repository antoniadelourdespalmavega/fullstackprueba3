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
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<EspecialidadDetalleDTO>> listar() {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarTodasDetalladas();
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Buscar especialidad por ID",
            description = "Obtiene los datos y configuraciones específicas de una especialidad clínica mediante su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidad encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = EspecialidadDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "404", description = "Especialidad no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/ordenado")
    public ResponseEntity<List<EspecialidadDetalleDTO>> listarOrdenadas() {
        List<EspecialidadDetalleDTO> lista = especialidadService.listarOrdenadasAlfabeticamente();
        return ResponseEntity.ok(lista);
    }
}