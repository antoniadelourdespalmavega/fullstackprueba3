package dc.duoc.horario_service.controller;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.DTO.HorarioDetalleDTO;
import dc.duoc.horario_service.exception.ErrorResponse;
import dc.duoc.horario_service.service.HorarioService;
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
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla de comunicación con el servicio de médicos al recuperar agendas.\", \"timestamp\": \"2026-06-25T22:45:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al leer el catálogo de bloques horarios.\", \"timestamp\": \"2026-06-25T22:45:01Z\" }")))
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
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"El bloque de horario con el ID especificado no existe.\", \"timestamp\": \"2026-06-25T22:45:02Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"El microservicio de Doctores no responde para consolidar la agenda.\", \"timestamp\": \"2026-06-25T22:45:03Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado en el core del gestor de turnos.\", \"timestamp\": \"2026-06-25T22:45:04Z\" }")))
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
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"La hora de inicio no puede ser posterior a la hora de término.\", \"timestamp\": \"2026-06-25T22:45:05Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"No se pudo validar la existencia del profesional médico debido a una caída del servicio externo.\", \"timestamp\": \"2026-06-25T22:45:06Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al registrar el bloque horario.\", \"timestamp\": \"2026-06-25T22:45:07Z\" }")))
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
            @ApiResponse(responseCode = "200", description = "Horario modificado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Error en validaciones de entrada\", \"message\": \"El formato del bloque horario provisto es incorrecto.\", \"timestamp\": \"2026-06-25T22:45:08Z\" }"))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"No se puede actualizar un bloque de horario que no existe.\", \"timestamp\": \"2026-06-25T22:45:09Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Falla de enlace temporal con el módulo externo de validación.\", \"timestamp\": \"2026-06-25T22:45:10Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al actualizar la disponibilidad.\", \"timestamp\": \"2026-06-25T22:45:11Z\" }")))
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
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"El bloque seleccionado para eliminar ya no existe.\", \"timestamp\": \"2026-06-25T22:45:12Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"No se puede procesar la baja debido a dependencias con APIs externas caídas.\", \"timestamp\": \"2026-06-25T22:45:13Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al borrar el bloque de la agenda.\", \"timestamp\": \"2026-06-25T22:45:14Z\" }")))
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
            @ApiResponse(responseCode = "200", description = "Horarios del doctor encontrados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"El profesional indicado no registra ningún turno configurado.\", \"timestamp\": \"2026-06-25T22:45:15Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Incapacidad de resolver la metadata del doctor por desconexión de la red.\", \"timestamp\": \"2026-06-25T22:45:16Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar turnos del profesional.\", \"timestamp\": \"2026-06-25T22:45:17Z\" }")))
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
            @ApiResponse(responseCode = "200", description = "Bloques libres recuperados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"No quedan bloques vacantes libres en la fecha solicitada.\", \"timestamp\": \"2026-06-25T22:45:18Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Error de sincronización con el pool externo de disponibilidad.\", \"timestamp\": \"2026-06-25T22:45:19Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar cupos disponibles.\", \"timestamp\": \"2026-06-25T22:45:20Z\" }")))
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
            @ApiResponse(responseCode = "200", description = "Horarios del día listados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HorarioDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Horario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Horario no encontrado\", \"message\": \"No hay turnos planificados para el día de la semana ingresado.\", \"timestamp\": \"2026-06-25T22:45:21Z\" }"))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"Imposible contrastar los días hábiles con el calendario central externo.\", \"timestamp\": \"2026-06-25T22:45:22Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al clasificar turnos por día.\", \"timestamp\": \"2026-06-25T22:45:23Z\" }")))
    })
    @GetMapping("/buscar/dia")
    public ResponseEntity<List<HorarioDetalleDTO>> buscarPorDia(
            @Parameter(description = "Nombre del día de la semana", example = "Lunes")
            @RequestParam String d) {
        return ResponseEntity.ok(horarioService.buscarPorDia(d));
    }
}