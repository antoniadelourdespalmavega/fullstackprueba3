package dc.duoc.horario_service;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.DTO.HorarioDetalleDTO;
import dc.duoc.horario_service.service.HorarioService;
import dc.duoc.horario_service.controller.HorarioController;
import dc.duoc.horario_service.exception.GlobalExceptionHandler; // 🆕 Importado para capturar errores de validación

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

import java.time.LocalDate; // 🆕 Importado
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Horarios Médicos (Modo Standalone)")
class HorarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private HorarioService horarioService;

    @InjectMocks
    private HorarioController horarioController;

    private ObjectMapper objectMapper;
    private HorarioDTO horarioDTO;
    private HorarioDetalleDTO horarioDetalleDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 🔄 CORREGIDO: Se inyecta el GlobalExceptionHandler para simular el comportamiento real de Spring con las validaciones
        this.mockMvc = MockMvcBuilders.standaloneSetup(horarioController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        horarioDTO = new HorarioDTO();
        horarioDTO.setId(1L);
        horarioDTO.setDoctorId(10L);
        horarioDTO.setDiaSemana("Lunes");
        horarioDTO.setFecha(LocalDate.of(2026, 6, 22)); // 🆕 CORREGIDO: Se asigna una fecha válida para pasar el @NotNull
        horarioDTO.setHoraInicio(LocalTime.of(9, 0));
        horarioDTO.setHoraFin(LocalTime.of(13, 0));
        horarioDTO.setEstadoHorarioId(1L);

        horarioDetalleDTO = new HorarioDetalleDTO();
        horarioDetalleDTO.setId(1L);
        horarioDetalleDTO.setDoctorId(10L);
        horarioDetalleDTO.setDiaSemana("Lunes");
        horarioDetalleDTO.setHoraInicio(LocalTime.of(9, 0));
        horarioDetalleDTO.setHoraFin(LocalTime.of(13, 0));
        horarioDetalleDTO.setDisponibilidad("Disponible");
        horarioDetalleDTO.setNombreDoctor("Dr/Dra. Casa M.D.");
    }

    @Test
    @DisplayName("GET /api/v1/horarios - Debería retornar 200 OK")
    void testEndpointListar() throws Exception {
        when(horarioService.listarSeguro()).thenReturn(List.of(horarioDetalleDTO));

        mockMvc.perform(get("/api/v1/horarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].diaSemana").value("Lunes"));
    }

    @Test
    @DisplayName("GET /api/v1/horarios/{id} - Debería retornar 200 OK")
    void testEndpointBuscarPorId() throws Exception {
        when(horarioService.obtenerHorarioDetalladoSeguro(1L)).thenReturn(horarioDetalleDTO);

        mockMvc.perform(get("/api/v1/horarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/v1/horarios - Debería retornar 201 CREATED")
    void testEndpointGuardar() throws Exception {
        when(horarioService.guardarSeguro(any(HorarioDTO.class))).thenReturn(horarioDTO);

        mockMvc.perform(post("/api/v1/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("PUT /api/v1/horarios/{id} - Debería retornar 200 OK")
    void testEndpointActualizar() throws Exception {
        when(horarioService.actualizarSeguro(eq(1L), any(HorarioDTO.class))).thenReturn(horarioDTO);

        mockMvc.perform(put("/api/v1/horarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(horarioDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/v1/horarios/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminar() throws Exception {
        doNothing().when(horarioService).eliminarSeguro(1L);

        mockMvc.perform(delete("/api/v1/horarios/1"))
                .andExpect(status().isNoContent());
    }
}