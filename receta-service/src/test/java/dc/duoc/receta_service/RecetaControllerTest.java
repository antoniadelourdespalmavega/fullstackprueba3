package dc.duoc.receta_service;

import dc.duoc.receta_service.DTO.RecetaDTO;
import dc.duoc.receta_service.DTO.RecetaDetalleDTO;
import dc.duoc.receta_service.controller.RecetaController;
import dc.duoc.receta_service.service.RecetaService;
import dc.duoc.receta_service.exception.GlobalExceptionHandler;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Recetas Médicas")
class RecetaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RecetaService recetaService;

    @InjectMocks
    private RecetaController recetaController;

    private ObjectMapper objectMapper;
    private RecetaDTO recetaDTO;
    private RecetaDetalleDTO recetaDetalleDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Vinculamos el manejador global de excepciones para validar las respuestas 400/404
        this.mockMvc = MockMvcBuilders.standaloneSetup(recetaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        // 🔄 CONFIGURACIÓN CORRECTA DEL DTO MODIFICADO
        recetaDTO = new RecetaDTO();
        recetaDTO.setId(1L);
        recetaDTO.setPacienteId(5L);
        recetaDTO.setDoctorId(10L);
        recetaDTO.setMedicamento("Paracetamol");
        recetaDTO.setDosificacion("500mg cada 8 horas");
        recetaDTO.setTipoRecetaId(2L); // ⚠️ Asegúrate de pasar un Long aquí (no una Fecha)
        recetaDTO.setFecha(LocalDate.of(2026, 6, 22)); // ⚠️ La fecha va estrictamente en el campo 'fecha'

        // Configuración del Detalle para los endpoints GET
        recetaDetalleDTO = new RecetaDetalleDTO();
        recetaDetalleDTO.setId(1L);
        recetaDetalleDTO.setPacienteId(5L);
        recetaDetalleDTO.setDoctorId(10L);
        recetaDetalleDTO.setMedicamento("Paracetamol");
        recetaDetalleDTO.setDosificacion("500mg cada 8 horas");
        recetaDetalleDTO.setTipoReceta("Retenida");
        recetaDetalleDTO.setNombrePaciente("Juan Perez");
        recetaDetalleDTO.setNombreDoctor("Dr. Casa M.D.");
        recetaDetalleDTO.setFecha(LocalDate.of(2026, 6, 22));
    }

    @Test
    @DisplayName("GET /api/v1/recetas - Debería retornar 200 OK")
    void testEndpointListar() throws Exception {
        when(recetaService.listarDetalladasSeguro()).thenReturn(List.of(recetaDetalleDTO));

        mockMvc.perform(get("/api/v1/recetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].medicamento").value("Paracetamol"));
    }

    @Test
    @DisplayName("GET /api/v1/recetas/{id} - Debería retornar 200 OK")
    void testEndpointBuscarPorId() throws Exception {
        when(recetaService.obtenerRecetaDetalladaSeguro(1L)).thenReturn(recetaDetalleDTO);

        mockMvc.perform(get("/api/v1/recetas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.medicamento").value("Paracetamol"));
    }

    @Test
    @DisplayName("POST /api/v1/recetas - Debería retornar 201 CREATED")
    void testEndpointGuardar() throws Exception {
        when(recetaService.guardarSeguro(any(RecetaDTO.class))).thenReturn(recetaDTO);

        mockMvc.perform(post("/api/v1/recetas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recetaDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("PUT /api/v1/recetas/{id} - Debería retornar 200 OK")
    void testEndpointActualizar() throws Exception {
        when(recetaService.actualizarSeguro(eq(1L), any(RecetaDTO.class))).thenReturn(recetaDTO);

        mockMvc.perform(put("/api/v1/recetas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recetaDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/v1/recetas/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminar() throws Exception {
        doNothing().when(recetaService).eliminarSeguro(1L);

        mockMvc.perform(delete("/api/v1/recetas/1"))
                .andExpect(status().isNoContent());
    }
}