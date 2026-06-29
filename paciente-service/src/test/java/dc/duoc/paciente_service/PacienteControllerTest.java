package dc.duoc.paciente_service;

import dc.duoc.paciente_service.DTO.PacienteDTO;
import dc.duoc.paciente_service.DTO.PacienteDetalleDTO;
import dc.duoc.paciente_service.controller.PacienteController;
import dc.duoc.paciente_service.service.PacienteService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper; // 🔄 Jackson oficial estándar
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Pacientes (Modo Standalone)")
class PacienteControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PacienteService pacienteService;

    @InjectMocks
    private PacienteController pacienteController;

    private ObjectMapper objectMapper;
    private PacienteDTO pacienteDTO;
    private PacienteDetalleDTO pacienteDetalleDTO;

    @BeforeEach
    void setUp() {
        // Inicialización aislada y rápida en modo Standalone
        MockitoAnnotations.openMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(pacienteController).build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        // Configuración de datos de prueba
        pacienteDTO = new PacienteDTO(1L, "12345678-9", "Juan", "Pérez", 1L, 30, "+56912345678");

        pacienteDetalleDTO = new PacienteDetalleDTO();
        pacienteDetalleDTO.setId(1L);
        pacienteDetalleDTO.setRut("12345678-9");
        pacienteDetalleDTO.setNombres("Juan");
        pacienteDetalleDTO.setApellidos("Pérez");
        pacienteDetalleDTO.setEdad(30);
        pacienteDetalleDTO.setTelefono("+56912345678");
        pacienteDetalleDTO.setGenero("Masculino");
    }

    @Test
    @DisplayName("GET /api/v1/pacientes - Debería retornar 200 OK y la lista de pacientes")
    void testEndpointListar() throws Exception {
        when(pacienteService.listarSeguro()).thenReturn(List.of(pacienteDetalleDTO));

        mockMvc.perform(get("/api/v1/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].rut").value("12345678-9"))
                .andExpect(jsonPath("$[0].nombres").value("Juan"));
    }

    @Test
    @DisplayName("GET /api/v1/pacientes/{id} - Debería retornar 200 OK y el paciente por ID")
    void testEndpointBuscarPorId() throws Exception {
        when(pacienteService.buscarPorIdSeguro(1L)).thenReturn(pacienteDetalleDTO);

        mockMvc.perform(get("/api/v1/pacientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rut").value("12345678-9"));
    }

    @Test
    @DisplayName("POST /api/v1/pacientes - Debería retornar 201 CREATED y el paciente guardado")
    void testEndpointGuardar() throws Exception {
        when(pacienteService.guardarSeguro(any(PacienteDTO.class))).thenReturn(pacienteDTO);

        mockMvc.perform(post("/api/v1/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rut").value("12345678-9"));
    }

    @Test
    @DisplayName("PUT /api/v1/pacientes/{id} - Debería retornar 200 OK y el paciente modificado")
    void testEndpointActualizar() throws Exception {
        when(pacienteService.actualizarSeguro(eq(1L), any(PacienteDTO.class))).thenReturn(pacienteDTO);

        mockMvc.perform(put("/api/v1/pacientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/v1/pacientes/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminar() throws Exception {
        doNothing().when(pacienteService).eliminarSeguro(1L);

        mockMvc.perform(delete("/api/v1/pacientes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/v1/pacientes/rut/{rut} - Debería retornar 200 OK y el paciente por RUT")
    void testEndpointBuscarPorRut() throws Exception {
        when(pacienteService.buscarPorRut("12345678-9")).thenReturn(pacienteDetalleDTO);

        mockMvc.perform(get("/api/v1/pacientes/rut/12345678-9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rut").value("12345678-9"));
    }

    @Test
    @DisplayName("GET /api/v1/pacientes/genero/{generoId} - Debería retornar 200 OK y filtrar por género")
    void testEndpointListarPorGenero() throws Exception {
        when(pacienteService.listarPorGenero(1L)).thenReturn(List.of(pacienteDetalleDTO));

        mockMvc.perform(get("/api/v1/pacientes/genero/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genero").value("Masculino"));
    }

    @Test
    @DisplayName("GET /api/v1/pacientes/buscar/apellido - Debería retornar 200 OK por coincidencia parcial")
    void testEndpointBuscarPorApellido() throws Exception {
        when(pacienteService.buscarPorApellido("Perez")).thenReturn(List.of(pacienteDetalleDTO));

        mockMvc.perform(get("/api/v1/pacientes/buscar/apellido")
                        .param("q", "Perez"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].apellidos").value("Pérez")); // 🔄 Corregido: Ahora lleva tilde para coincidir con el Mock
    }
}