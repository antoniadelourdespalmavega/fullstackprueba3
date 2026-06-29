package dc.duoc.historial_service;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.DTO.HistorialDetalleDTO;
import dc.duoc.historial_service.service.HistorialService;
import dc.duoc.historial_service.controller.HistorialController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper; // 🔄 Corregido: Jackson estándar oficial
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Historial Clínico (Modo Standalone)")
class HistorialControllerTest {

    private MockMvc mockMvc;

    @Mock
    private HistorialService historialService;

    @InjectMocks
    private HistorialController historialController;

    private ObjectMapper objectMapper;
    private HistorialDTO historialDTO;
    private HistorialDetalleDTO historialDetalleDTO;

    @BeforeEach
    void setUp() {
        // Inicialización nativa y rápida sin levantar el contexto completo de Spring
        MockitoAnnotations.openMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(historialController).build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        historialDTO = new HistorialDTO();
        historialDTO.setId(1L);
        historialDTO.setPacienteId(50L);
        historialDTO.setFecha(LocalDate.of(2026, 6, 21));
        historialDTO.setDiagnostico("Gripe común");
        historialDTO.setTratamiento("Reposo y Paracetamol");
        historialDTO.setTipoAtencionId(3L);

        historialDetalleDTO = new HistorialDetalleDTO();
        historialDetalleDTO.setId(1L);
        historialDetalleDTO.setPacienteId(50L);
        historialDetalleDTO.setFecha(LocalDate.of(2026, 6, 21));
        historialDetalleDTO.setDiagnostico("Gripe común");
        historialDetalleDTO.setTratamiento("Reposo y Paracetamol");
    }

    @Test
    @DisplayName("GET /api/v1/historiales - Debería retornar 200 OK y la lista de todos los historiales")
    void testEndpointListar() throws Exception {
        when(historialService.listarDetallados()).thenReturn(List.of(historialDetalleDTO));

        mockMvc.perform(get("/api/v1/historiales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].diagnostico").value("Gripe común"));
    }

    @Test
    @DisplayName("GET /api/v1/historiales/{id} - Debería retornar 200 OK y el detalle seguro")
    void testEndpointBuscarPorId() throws Exception {
        when(historialService.obtenerHistorialDetalladoSeguro(1L)).thenReturn(historialDetalleDTO);

        mockMvc.perform(get("/api/v1/historiales/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.diagnostico").value("Gripe común"));
    }

    @Test
    @DisplayName("POST /api/v1/historiales - Debería guardar y retornar 201 CREATED")
    void testEndpointGuardar() throws Exception {
        when(historialService.guardarSeguro(any(HistorialDTO.class))).thenReturn(historialDTO);

        mockMvc.perform(post("/api/v1/historiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(historialDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("PUT /api/v1/historiales/{id} - Debería actualizar y retornar 200 OK")
    void testEndpointActualizar() throws Exception {
        when(historialService.actualizarSeguro(eq(1L), any(HistorialDTO.class))).thenReturn(historialDTO);

        mockMvc.perform(put("/api/v1/historiales/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(historialDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/v1/historiales/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminar() throws Exception {
        Long idParaEliminar = 1L;
        doNothing().when(historialService).eliminarSeguro(idParaEliminar);

        mockMvc.perform(delete("/api/v1/historiales/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/v1/historiales/paciente/{pacienteId} - Debería retornar lista por paciente")
    void testEndpointBuscarPorPaciente() throws Exception {
        when(historialService.buscarPorPacienteId(50L)).thenReturn(List.of(historialDetalleDTO));

        mockMvc.perform(get("/api/v1/historiales/paciente/50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pacienteId").value(50));
    }

    @Test
    @DisplayName("GET /api/v1/historiales/buscar/diagnostico - Debería retornar por coincidencia de diagnóstico")
    void testEndpointBuscarPorDiagnostico() throws Exception {
        when(historialService.buscarPorDiagnostico("Gripe")).thenReturn(List.of(historialDetalleDTO));

        mockMvc.perform(get("/api/v1/historiales/buscar/diagnostico")
                        .param("q", "Gripe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].diagnostico").value("Gripe común"));
    }

    @Test
    @DisplayName("GET /api/v1/historiales/buscar/tratamiento - Debería retornar por coincidencia de tratamiento")
    void testEndpointBuscarPorTratamiento() throws Exception {
        when(historialService.buscarPorTratamientoCritico("Paracetamol")).thenReturn(List.of(historialDetalleDTO));

        mockMvc.perform(get("/api/v1/historiales/buscar/tratamiento")
                        .param("t", "Paracetamol"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tratamiento").value("Reposo y Paracetamol"));
    }

    @Test
    @DisplayName("GET /api/v1/historiales/tipo-atencion/{tipoAtencionId} - Debería filtrar por tipo atención")
    void testEndpointBuscarPorTipoAtencion() throws Exception {
        when(historialService.buscarPorTipoAtencionId(3L)).thenReturn(List.of(historialDetalleDTO));

        mockMvc.perform(get("/api/v1/historiales/tipo-atencion/3"))
                .andExpect(status().isOk());
    }
}