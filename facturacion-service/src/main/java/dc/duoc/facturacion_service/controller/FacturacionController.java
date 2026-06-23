package dc.duoc.facturacion_service.controller;

import dc.duoc.facturacion_service.DTO.FacturacionDTO;
import dc.duoc.facturacion_service.DTO.FacturacionDetalleDTO;
import dc.duoc.facturacion_service.model.Facturacion;
import dc.duoc.facturacion_service.service.FacturacionService;
import dc.duoc.facturacion_service.exception.ErrorResponse;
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
        name = "Gestión de Facturaciones",
        description = "Operaciones disponibles para la administración de transacciones financieras, cobros clínicos y emisión de comprobantes"
)
@RestController
@RequestMapping("/api/v1/facturaciones")
public class FacturacionController {

    @Autowired
    private FacturacionService facturacionService;

    @Operation(summary = "Listar facturaciones", description = "Obtiene el historial completo de comprobantes emitidos.")
    @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class))))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public ResponseEntity<List<FacturacionDetalleDTO>> listar() {
        return ResponseEntity.ok(facturacionService.listar());
    }

    @Operation(summary = "Buscar factura por ID")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacturacionDetalleDTO.class)))
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<FacturacionDetalleDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.obtenerDetallePorId(id));
    }

    @Operation(summary = "Emitir nueva factura")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = Facturacion.class)))
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<Facturacion> guardar(@Valid @RequestBody FacturacionDTO dto) {
        return new ResponseEntity<>(facturacionService.guardarSeguro(dto), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar cobro por ID")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Facturacion.class)))
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<Facturacion> actualizar(@PathVariable Long id, @Valid @RequestBody FacturacionDTO dto) {
        facturacionService.buscarPorIdSeguro(id);
        dto.setId(id);
        return ResponseEntity.ok(facturacionService.guardarSeguro(dto));
    }

    @Operation(summary = "Anular / Eliminar registro contable")
    @ApiResponse(responseCode = "204")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        facturacionService.buscarPorIdSeguro(id);
        facturacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar cobros por estado de pago")
    @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/buscar/estado")
    public ResponseEntity<List<FacturacionDetalleDTO>> buscarPorEstadoPago(@RequestParam Long estadoPagoId) {
        return ResponseEntity.ok(facturacionService.buscarPorEstado(estadoPagoId));
    }

    @Operation(summary = "Reporte de montos que superen un mínimo")
    @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/reporte/altos")
    public ResponseEntity<List<FacturacionDetalleDTO>> listarMontosAltos(@RequestParam Double minimo) {
        return ResponseEntity.ok(facturacionService.listarMontosAltos(minimo));
    }

    @Operation(summary = "Obtener facturación de una cita médica")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacturacionDetalleDTO.class)))
    @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/cita/{citaId}")
    public ResponseEntity<FacturacionDetalleDTO> buscarPorCita(@PathVariable Long citaId) {
        return ResponseEntity.ok(facturacionService.buscarPorCitaId(citaId));
    }

    @Operation(summary = "Filtrar facturas por fecha de emisión")
    @ApiResponse(responseCode = "200", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class))))
    @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/fecha")
    public ResponseEntity<List<FacturacionDetalleDTO>> buscarPorFecha(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(facturacionService.listarPorFechaEmision(fecha));
    }
}