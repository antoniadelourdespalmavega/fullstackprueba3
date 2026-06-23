package dc.duoc.horario_service.controller;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.DTO.HorarioDetalleDTO;
import dc.duoc.horario_service.exception.ErrorResponse;
import dc.duoc.horario_service.service.HorarioService;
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
        name = "Gestión de Horarios",
        description = "Operaciones disponibles para administrar la disponibilidad horaria de los doctores"
)
@RestController
@RequestMapping("/api/v1/horarios")
public class HorarioController {

    @Autowired
    private HorarioService horarioService;

    @Operation(
            summary = "Listar horarios",
            description = "Obtiene el listado completo de los bloques de horarios registrados en el sistema de salud."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horarios listados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<HorarioDetalleDTO>> listar() {
        return ResponseEntity.ok(horarioService.listarSeguro());
    }

    @Operation(
            summary = "Buscar horario por ID",
            description = "Obtiene la información de un bloque horario específico, incluyendo la metadata del doctor asociado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<HorarioDetalleDTO> buscarPorId(
            @Parameter(description = "ID del bloque horario", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(horarioService.obtenerHorarioDetalladoSeguro(id));
    }

    @Operation(
            summary = "Registrar un horario",
            description = "Crea un nuevo bloque de atención para un doctor."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Horario creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<HorarioDTO> guardar(@Valid @RequestBody HorarioDTO dto) {
        return new ResponseEntity<>(horarioService.guardarSeguro(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar un horario",
            description = "Modifica los datos y el estado de un bloque horario existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<HorarioDTO> actualizar(
            @Parameter(description = "ID del horario a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody HorarioDTO dto) {
        return ResponseEntity.ok(horarioService.actualizarSeguro(id, dto));
    }

    @Operation(
            summary = "Eliminar un horario",
            description = "Remueve físicamente el bloque de horario del sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Horario eliminado correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        horarioService.eliminarSeguro(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Filtrar horarios por Doctor ID",
            description = "Obtiene toda la agenda y disponibilidad horaria perteneciente a un doctor específico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<HorarioDetalleDTO>> buscarPorDoctor(
            @Parameter(description = "ID del profesional médico", example = "1")
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(horarioService.buscarPorDoctor(doctorId));
    }

    @Operation(
            summary = "Filtrar horarios disponibles",
            description = "Obtiene los bloques clasificados bajo el estado disponible (ID 1)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/disponibles")
    public ResponseEntity<List<HorarioDetalleDTO>> buscarDisponibles() {
        return ResponseEntity.ok(horarioService.listarDisponibles());
    }

    @Operation(
            summary = "Buscar horarios por día de la semana",
            description = "Obtiene la agenda médica planificada para un día específico (ej. Lunes, Martes)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/buscar/dia")
    public ResponseEntity<List<HorarioDetalleDTO>> buscarPorDia(
            @Parameter(description = "Nombre del día de la semana", example = "Lunes")
            @RequestParam String d) {
        return ResponseEntity.ok(horarioService.buscarPorDia(d));
    }
}