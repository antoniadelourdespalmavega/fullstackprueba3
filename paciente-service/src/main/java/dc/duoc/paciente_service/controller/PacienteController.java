package dc.duoc.paciente_service.controller;

import dc.duoc.paciente_service.DTO.PacienteDTO;
import dc.duoc.paciente_service.DTO.PacienteDetalleDTO;
import dc.duoc.paciente_service.exception.ErrorResponse;
import dc.duoc.paciente_service.service.PacienteService;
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
        name = "Pacientes",
        description = "Operaciones disponibles para la gestión de datos demográficos y clínicos de los pacientes"
)
@RestController
@RequestMapping("/api/v1/pacientes")
public class PacienteController {

    @Autowired
    private PacienteService pacienteService;

    @Operation(
            summary = "Listar pacientes",
            description = "Obtiene el listado completo de pacientes registrados en el sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pacientes listados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PacienteDetalleDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<PacienteDetalleDTO>> listar() {
        List<PacienteDetalleDTO> lista = pacienteService.listarSeguro();
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Buscar paciente por ID",
            description = "Obtiene los detalles específicos de un paciente según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PacienteDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PacienteDetalleDTO> buscarPorId(
            @Parameter(description = "ID del paciente", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.buscarPorIdSeguro(id));
    }

    @Operation(
            summary = "Crear paciente",
            description = "Registra un nuevo paciente en el sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paciente creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PacienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PacienteDTO> guardar(@Valid @RequestBody PacienteDTO dto) {
        PacienteDTO nuevoPaciente = pacienteService.guardarSeguro(dto);
        return new ResponseEntity<>(nuevoPaciente, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar paciente",
            description = "Modifica los datos de un paciente existente según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PacienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PacienteDTO> actualizar(
            @Parameter(description = "ID del paciente a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PacienteDTO dto) {
        PacienteDTO actualizado = pacienteService.actualizarSeguro(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @Operation(
            summary = "Eliminar paciente",
            description = "Elimina un paciente del sistema según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Paciente eliminado correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pacienteService.eliminarSeguro(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar paciente por RUT",
            description = "Obtiene la información de un paciente mediante su número de RUT único."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PacienteDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/rut/{rut}")
    public ResponseEntity<PacienteDetalleDTO> buscarPorRut(
            @Parameter(description = "RUT del paciente sin puntos y con guion", example = "12345678-9")
            @PathVariable String rut) {
        return ResponseEntity.ok(pacienteService.buscarPorRut(rut));
    }

    @Operation(
            summary = "Listar pacientes por género",
            description = "Filtra y obtiene los pacientes pertenecientes a un determinado ID de género."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PacienteDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/genero/{generoId}")
    public ResponseEntity<List<PacienteDetalleDTO>> listarPorGenero(
            @Parameter(description = "ID del género", example = "1")
            @PathVariable Long generoId) {
        List<PacienteDetalleDTO> lista = pacienteService.listarPorGenero(generoId);
        return ResponseEntity.ok(lista);
    }

    @Operation(
            summary = "Buscar pacientes por Apellido",
            description = "Realiza una búsqueda avanzada filtrando para obtener coincidencias por el apellido del paciente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PacienteDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/buscar/apellido")
    public ResponseEntity<List<PacienteDetalleDTO>> buscarPorApellido(
            @Parameter(description = "Texto parcial o palabra clave del apellido", example = "Perez")
            @RequestParam String q) {
        List<PacienteDetalleDTO> resultados = pacienteService.buscarPorApellido(q);
        return ResponseEntity.ok(resultados);
    }
}