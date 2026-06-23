package dc.duoc.doctor_service.controller;

import dc.duoc.doctor_service.DTO.DoctorDTO;
import dc.duoc.doctor_service.DTO.DoctorDetalleDTO;
import dc.duoc.doctor_service.mapper.DoctorMapper;
import dc.duoc.doctor_service.model.Doctor;
import dc.duoc.doctor_service.service.DoctorService;
import dc.duoc.doctor_service.exception.ErrorResponse;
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
        name = "Gestión de Doctores",
        description = "Operaciones disponibles para el registro, estado y búsquedas del personal médico"
)
@RestController
@RequestMapping("/api/v1/doctores")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Operation(
            summary = "Listar doctores",
            description = "Obtiene el listado completo y detallado de los doctores registrados resolviendo su especialidad por OpenFeign."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctores listados correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DoctorDetalleDTO.class)))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<DoctorDetalleDTO>> listar() {
        List<DoctorDetalleDTO> doctores = doctorService.listarDetallados();
        return ResponseEntity.ok(doctores);
    }

    @Operation(
            summary = "Buscar doctor por ID",
            description = "Obtiene la ficha detallada de un doctor en específico según su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DoctorDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<DoctorDetalleDTO> buscarPorId(
            @Parameter(description = "ID único del doctor", example = "1")
            @PathVariable Long id) {
        DoctorDetalleDTO doctorDetalle = doctorService.obtenerDoctorDetallado(id);
        return ResponseEntity.ok(doctorDetalle);
    }

    @Operation(
            summary = "Registrar nuevo doctor",
            description = "Registra un nuevo profesional médico en la base de datos a partir de los datos validados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Doctor creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Doctor.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Doctor> guardar(@Valid @RequestBody DoctorDTO doctorDTO) {
        Doctor nuevoDoctor = doctorMapper.toEntity(doctorDTO);
        Doctor guardado = doctorService.guardar(nuevoDoctor);
        return new ResponseEntity<>(guardado, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar doctor por ID",
            description = "Modifica los datos del registro de un doctor existente según su identificador único."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Doctor.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<Doctor> actualizar(
            @Parameter(description = "ID del doctor a actualizar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody DoctorDTO doctorDTO) {
        Doctor doctorExistente = doctorMapper.toEntity(doctorDTO);
        doctorExistente.setId(id);
        Doctor actualizado = doctorService.actualizar(doctorExistente);
        return ResponseEntity.ok(actualizado);
    }

    @Operation(
            summary = "Eliminar doctor por ID",
            description = "Elimina físicamente el registro del doctor del sistema clínico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Doctor eliminado correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del doctor a eliminar", example = "1")
            @PathVariable Long id) {
        doctorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Filtrar por especialidad",
            description = "Obtiene la lista de doctores asociados al ID de una especialidad específica."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DoctorDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/especialidad/{specialtyId}")
    public ResponseEntity<List<DoctorDetalleDTO>> buscarPorEspecialidad(
            @Parameter(description = "ID de la especialidad médica", example = "2")
            @PathVariable Long specialtyId) {
        List<DoctorDetalleDTO> doctores = doctorService.listarPorEspecialidad(specialtyId);
        return ResponseEntity.ok(doctores);
    }

    @Operation(
            summary = "Buscar por número de colegiado",
            description = "Busca de forma exacta un doctor a partir de su número único de colegiado profesional."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = DoctorDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/colegiado/{numeroColegiado}")
    public ResponseEntity<DoctorDetalleDTO> buscarPorColegiado(
            @Parameter(description = "Número único de colegiatura", example = "COL-98754")
            @PathVariable String numeroColegiado) {
        DoctorDetalleDTO doctor = doctorService.buscarPorNumeroColegiado(numeroColegiado);
        return ResponseEntity.ok(doctor);
    }

    @Operation(
            summary = "Buscar doctores por apellido",
            description = "Filtra la lista de doctores cuyo apellido coincida parcialmente con el término de búsqueda (Ignore Case)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DoctorDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/buscar/apellido")
    public ResponseEntity<List<DoctorDetalleDTO>> buscarPorApellido(
            @Parameter(description = "Apellido paterno o materno a buscar", example = "Pérez")
            @RequestParam String apellido) {
        List<DoctorDetalleDTO> doctores = doctorService.buscarPorApellido(apellido);
        return ResponseEntity.ok(doctores);
    }

    @Operation(
            summary = "Filtrar doctores globales por ID de estado",
            description = "Obtiene la lista completa de doctores en el sistema clínico que tengan un ID de estado específico (Ej: 1 = Activo)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor encontrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DoctorDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Doctor no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/estado/{estadoId}")
    public ResponseEntity<List<DoctorDetalleDTO>> buscarPorEstado(
            @Parameter(description = "ID del estado del doctor (Ej: 1 para Activos)", example = "1")
            @PathVariable Long estadoId) {
        List<DoctorDetalleDTO> doctores = doctorService.listarPorEstado(estadoId);
        return ResponseEntity.ok(doctores);
    }
}