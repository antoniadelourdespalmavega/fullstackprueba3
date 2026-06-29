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
import io.swagger.v3.oas.annotations.media.ExampleObject; // 🎯 IMPORTANTE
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
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Facturaciones listadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al recuperar el historial financiero.\", \"timestamp\": \"2026-06-25T23:40:00Z\" }")))
    })
    @GetMapping
    public ResponseEntity<List<FacturacionDetalleDTO>> listar() {
        return ResponseEntity.ok(facturacionService.listar());
    }

    @Operation(summary = "Buscar factura por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = FacturacionDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "Factura no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"El comprobante con el ID especificado no existe en contabilidad.\", \"timestamp\": \"2026-06-25T23:41:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar la factura.\", \"timestamp\": \"2026-06-25T23:42:00Z\" }")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<FacturacionDetalleDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.obtenerDetallePorId(id));
    }

    @Operation(summary = "Emitir nueva factura")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Factura creada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Facturacion.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida u operación incorrecta", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 400, \"error\": \"Operación de facturación inválida\", \"message\": \"El monto total del cobro clínico no puede ser negativo o nulo.\", \"timestamp\": \"2026-06-25T23:43:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al emitir la transacción contable.\", \"timestamp\": \"2026-06-25T23:44:00Z\" }")))
    })
    @PostMapping
    public ResponseEntity<Facturacion> guardar(@Valid @RequestBody FacturacionDTO dto) {
        return new ResponseEntity<>(facturacionService.guardarSeguro(dto), HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar cobro por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura actualizada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Facturacion.class))),
            @ApiResponse(responseCode = "404", description = "Factura no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se puede modificar; el ID de factura no existe.\", \"timestamp\": \"2026-06-25T23:45:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al actualizar la transacción.\", \"timestamp\": \"2026-06-25T23:46:00Z\" }")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<Facturacion> actualizar(@PathVariable Long id, @Valid @RequestBody FacturacionDTO dto) {
        facturacionService.buscarPorIdSeguro(id);
        dto.setId(id);
        return ResponseEntity.ok(facturacionService.guardarSeguro(dto));
    }

    @Operation(summary = "Anular / Eliminar registro contable")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro contable eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Factura no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se puede eliminar; la factura indicada no existe.\", \"timestamp\": \"2026-06-25T23:47:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al purgar el asiento contable.\", \"timestamp\": \"2026-06-25T23:48:00Z\" }")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        facturacionService.buscarPorIdSeguro(id);
        facturacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filtrar cobros por estado de pago")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial filtrado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No existen cobros registrados con el ID de estado de pago solicitado.\", \"timestamp\": \"2026-06-25T23:49:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar cobros por estado.\", \"timestamp\": \"2026-06-25T23:50:00Z\" }")))
    })
    @GetMapping("/buscar/estado")
    public ResponseEntity<List<FacturacionDetalleDTO>> buscarPorEstadoPago(@RequestParam Long estadoPagoId) {
        return ResponseEntity.ok(facturacionService.buscarPorEstado(estadoPagoId));
    }

    @Operation(summary = "Reporte de montos que superen un mínimo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte generado correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"Ninguna transacción registrada supera el monto mínimo indicado.\", \"timestamp\": \"2026-06-25T23:51:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al procesar el reporte de montos.\", \"timestamp\": \"2026-06-25T23:52:00Z\" }")))
    })
    @GetMapping("/reporte/altos")
    public ResponseEntity<List<FacturacionDetalleDTO>> listarMontosAltos(@RequestParam Double minimo) {
        return ResponseEntity.ok(facturacionService.listarMontosAltos(minimo));
    }

    @Operation(summary = "Obtener facturación de una cita médica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura de la cita encontrada correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = FacturacionDetalleDTO.class))),
            @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"La cita médica indicada aún no cuenta con un cobro asociado.\", \"timestamp\": \"2026-06-25T23:53:00Z\" }"))),
            // 🎯 RESILIENCIA: Mapeamos el 503 por si cita-service está fuera de línea
            @ApiResponse(responseCode = "503", description = "Servicio externo no disponible", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 503, \"error\": \"Service Unavailable\", \"message\": \"El microservicio remoto de Citas Médicas no responde.\", \"timestamp\": \"2026-06-25T23:54:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al buscar el cobro por ID de cita.\", \"timestamp\": \"2026-06-25T23:55:00Z\" }")))
    })
    @GetMapping("/cita/{citaId}")
    public ResponseEntity<FacturacionDetalleDTO> buscarPorCita(@PathVariable Long citaId) {
        return ResponseEntity.ok(facturacionService.buscarPorCitaId(citaId));
    }

    @Operation(summary = "Filtrar facturas por fecha de emisión")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Facturas recuperadas correctamente", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = FacturacionDetalleDTO.class)))),
            @ApiResponse(responseCode = "404", description = "No se encontraron facturas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 404, \"error\": \"Recurso no encontrado\", \"message\": \"No se registran transacciones contables en la fecha indicada.\", \"timestamp\": \"2026-06-25T23:56:00Z\" }"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(value = "{ \"status\": 500, \"error\": \"Internal Server Error\", \"message\": \"Error inesperado al filtrar por fecha de emisión.\", \"timestamp\": \"2026-06-25T23:57:00Z\" }")))
    })
    @GetMapping("/fecha")
    public ResponseEntity<List<FacturacionDetalleDTO>> buscarPorFecha(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(facturacionService.listarPorFechaEmision(fecha));
    }
}