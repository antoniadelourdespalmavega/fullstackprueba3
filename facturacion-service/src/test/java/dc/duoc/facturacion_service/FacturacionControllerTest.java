package dc.duoc.facturacion_service;

import dc.duoc.facturacion_service.DTO.FacturacionDTO;
import dc.duoc.facturacion_service.DTO.FacturacionDetalleDTO;
import dc.duoc.facturacion_service.exception.FacturaNotFoundException;
import dc.duoc.facturacion_service.exception.GlobalExceptionHandler;
import dc.duoc.facturacion_service.model.Facturacion;
import dc.duoc.facturacion_service.service.FacturacionService;
import dc.duoc.facturacion_service.controller.FacturacionController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Facturaciones (Modo Standalone)")
class FacturacionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private FacturacionService facturacionService;

    @InjectMocks
    private FacturacionController facturacionController;

    private ObjectMapper objectMapper;
    private FacturacionDTO facturaDTO;
    private FacturacionDetalleDTO facturacionDetalleDTO;
    private Facturacion facturacionEntidad;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(facturacionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        facturaDTO = new FacturacionDTO();
        facturaDTO.setId(1L);
        facturaDTO.setCitaId(100L);
        facturaDTO.setMonto(25000.0);
        facturaDTO.setEstadoPagoId(2L);
        facturaDTO.setFechaEmision(LocalDate.of(2026, 6, 15));

        facturacionDetalleDTO = new FacturacionDetalleDTO();
        facturacionDetalleDTO.setId(1L);
        facturacionDetalleDTO.setCitaId(100L);
        facturacionDetalleDTO.setMonto(25000.0);
        facturacionDetalleDTO.setFechaEmision(LocalDate.of(2026, 6, 15));

        facturacionEntidad = new Facturacion();
        facturacionEntidad.setId(1L);
        facturacionEntidad.setCitaId(100L);
        facturacionEntidad.setMonto(25000.0);
        facturacionEntidad.setEstadoPagoId(2L);
        facturacionEntidad.setFechaEmision(LocalDate.of(2026, 6, 15));
    }

    @Test
    @DisplayName("GET /api/v1/facturaciones - Debería retornar 200 OK")
    void testEndpointListarFacturaciones() throws Exception {
        when(facturacionService.listar()).thenReturn(List.of(facturacionDetalleDTO));
        mockMvc.perform(get("/api/v1/facturaciones"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/v1/facturaciones - Debería retornar 201 CREATED")
    void testEndpointGuardarFactura() throws Exception {
        when(facturacionService.guardarSeguro(any(FacturacionDTO.class))).thenReturn(facturacionEntidad);
        mockMvc.perform(post("/api/v1/facturaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facturaDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /api/v1/facturaciones/buscar/estado - Debería retornar 404 NOT FOUND si no hay facturas")
    void testEndpointBuscarPorEstadoPago_Vacio_DeberiaRetornar404() throws Exception {
        // 🔄 Mensaje cambiado a "No se encontraron facturas"
        when(facturacionService.buscarPorEstado(3L)).thenThrow(new FacturaNotFoundException("No se encontraron facturas"));

        mockMvc.perform(get("/api/v1/facturaciones/buscar/estado")
                        .param("estadoPagoId", "3"))
                .andExpect(status().isNotFound())
                // 🔄 CORREGIDO: Compara contra el mensaje exacto que viaja en la excepción lanzada
                .andExpect(jsonPath("$.mensaje").value("No se encontraron facturas"));
    }

    @Test
    @DisplayName("GET /api/v1/facturaciones/reporte/altos - Debería retornar 404 NOT FOUND si no superan el monto")
    void testEndpointListarMontosAltos_Vacio_DeberiaRetornar404() throws Exception {
        when(facturacionService.listarMontosAltos(90000.0)).thenThrow(new FacturaNotFoundException("No se encontraron registros"));

        mockMvc.perform(get("/api/v1/facturaciones/reporte/altos")
                        .param("minimo", "90000.0"))
                .andExpect(status().isNotFound());
    }
}