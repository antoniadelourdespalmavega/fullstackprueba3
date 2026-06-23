package dc.duoc.historial_service.controller;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.DTO.HistorialDetalleDTO;
import dc.duoc.historial_service.exception.ErrorResponse;
import dc.duoc.historial_service.service.HistorialService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "201", description = "Historial clínico creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HistorialDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "204", description = "Historial clínico eliminada correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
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
            @ApiResponse(responseCode = "200", description = "Historial clínico encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HistorialDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Historial clínico no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/tipo-atencion/{tipoAtencionId}")
    public ResponseEntity<List<HistorialDetalleDTO>> buscarPorTipoAtencion(
            @Parameter(description = "ID del tipo de atención médica", example = "2")
            @PathVariable Long tipoAtencionId) {
        List<HistorialDetalleDTO> resultados = historialService.buscarPorTipoAtencionId(tipoAtencionId);
        return ResponseEntity.ok(resultados);
    }
}