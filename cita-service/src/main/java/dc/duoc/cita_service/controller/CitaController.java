package dc.duoc.cita_service.controller;

import dc.duoc.cita_service.DTO.CitaDTO;
import dc.duoc.cita_service.DTO.CitaDetalleDTO;
import dc.duoc.cita_service.mapper.CitaMapper;
import dc.duoc.cita_service.model.Cita;
import dc.duoc.cita_service.service.CitaService;
import dc.duoc.cita_service.exception.ErrorResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(
        name = "Gestión de Citas",
        description = "Operaciones disponibles para el agendamiento y seguimiento de citas médicas"
)
@RestController
@RequestMapping("/api/v1/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaMapper citaMapper;

    @Operation(
            summary = "Listar todas las citas",
            description = "Obtiene el listado completo y detallado de todas las citas médicas registradas en el sistema, resolviendo dependencias por OpenFeign."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<CitaDetalleDTO>> listar() {
        List<CitaDetalleDTO> citas = citaService.listarDetalladas();
        return ResponseEntity.ok(citas);
    }

    @Operation(
            summary = "Buscar cita por ID",
            description = "Obtiene el detalle completo de una cita médica específica según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CitaDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible (Timeout o Caída)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<CitaDetalleDTO> buscarPorId(
            @Parameter(description = "ID único de la cita médica", example = "1")
            @PathVariable Long id) {
        CitaDetalleDTO cita = citaService.obtenerCitaDetallada(id);
        return ResponseEntity.ok(cita);
    }

    @Operation(
            summary = "Registrar nueva cita",
            description = "Registra una nueva cita médica en el sistema a partir de los datos validados del DTO de entrada."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Cita.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Cita> guardar(@Valid @RequestBody CitaDTO dto) {
        Cita nuevaCita = citaMapper.toEntity(dto);
        Cita guardada = citaService.guardar(nuevaCita);
        return new ResponseEntity<>(guardada, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar cita por ID",
            description = "Modifica los datos de una cita médica existente según su identificador único utilizando un DTO."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Cita.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizar(
            @Parameter(description = "ID de la cita a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CitaDTO dto) {
        Cita citaExistente = citaMapper.toEntity(dto);
        citaExistente.setId(id);
        Cita actualizada = citaService.actualizar(citaExistente);
        return ResponseEntity.ok(actualizada);
    }

    @Operation(
            summary = "Eliminar cita por ID",
            description = "Elimina físicamente los registros de una cita médica del sistema según su ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita eliminada correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la cita a eliminar", example = "1")
            @PathVariable Long id) {
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Filtrar por estado",
            description = "Obtiene una lista de las citas filtradas por el identificador único de su estado clínico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/estado/{estadoId}")
    public ResponseEntity<List<CitaDetalleDTO>> buscarPorEstado(
            @Parameter(description = "ID del estado de la cita", example = "1")
            @PathVariable Long estadoId) {
        List<CitaDetalleDTO> citas = citaService.listarPorEstado(estadoId);
        return ResponseEntity.ok(citas);
    }

    @Operation(
            summary = "Citas de hoy",
            description = "Obtiene de forma dinámica la lista de todas las citas calendarizadas para el día de la fecha actual."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/hoy")
    public ResponseEntity<List<CitaDetalleDTO>> buscarCitasDeHoy() {
        List<CitaDetalleDTO> citas = citaService.listarCitasDeHoy();
        return ResponseEntity.ok(citas);
    }

    @Operation(
            summary = "Historial clínico por paciente",
            description = "Obtiene cronológicamente todas las citas asociadas a un identificador de paciente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<CitaDetalleDTO>> buscarPorPaciente(
            @Parameter(description = "ID del paciente a buscar", example = "2")
            @PathVariable Long pacienteId) {
        List<CitaDetalleDTO> citas = citaService.listarPorPaciente(pacienteId);
        return ResponseEntity.ok(citas);
    }

    @Operation(
            summary = "Próximas citas de un doctor",
            description = "Obtiene las citas futuras agendadas correspondientes a un doctor en específico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/doctor/{doctorId}/proximas")
    public ResponseEntity<List<CitaDetalleDTO>> buscarProximasDeDoctor(
            @Parameter(description = "ID del doctor a consultar", example = "3")
            @PathVariable Long doctorId) {
        List<CitaDetalleDTO> citas = citaService.listarProximasDeDoctor(doctorId);
        return ResponseEntity.ok(citas);
    }

    @Operation(
            summary = "Filtrar citas por rango de fechas",
            description = "Devuelve las citas agendadas dentro de un periodo delimitado por dos fechas (YYYY-MM-DD)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = CitaDetalleDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/rango")
    public ResponseEntity<List<CitaDetalleDTO>> buscarPorRango(
            @Parameter(description = "Fecha de inicio del rango", example = "2026-06-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Fecha de término del rango", example = "2026-06-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<CitaDetalleDTO> citas = citaService.listarPorRangoFechas(inicio, fin);
        return ResponseEntity.ok(citas);
    }
}