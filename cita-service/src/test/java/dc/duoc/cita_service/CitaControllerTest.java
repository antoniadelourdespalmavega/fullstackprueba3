package dc.duoc.cita_service;

import dc.duoc.cita_service.DTO.CitaDTO;
import dc.duoc.cita_service.DTO.CitaDetalleDTO;
import dc.duoc.cita_service.DTO.CitaInputDTO;
import dc.duoc.cita_service.mapper.CitaMapper;
import dc.duoc.cita_service.model.Cita;
import dc.duoc.cita_service.service.CitaService;
import dc.duoc.cita_service.controller.CitaController;
import dc.duoc.cita_service.exception.CitaNotFoundException;
import dc.duoc.cita_service.exception.GlobalExceptionHandler;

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

@DisplayName("Pruebas en la capa Controller de Citas (Modo Standalone)")
class CitaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CitaService citaService;

    @Mock
    private CitaMapper citaMapper;

    @InjectMocks
    private CitaController citaController;

    private ObjectMapper objectMapper;
    private CitaDetalleDTO citaDetalleDTO;
    private CitaInputDTO citaInputDTO;
    private Cita citaFinal;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(citaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        citaDetalleDTO = new CitaDetalleDTO();
        citaDetalleDTO.setIdCita(1L);
        citaDetalleDTO.setFecha(LocalDate.now());
        citaDetalleDTO.setMotivo("Consulta de Control");
        citaDetalleDTO.setEstado("CONFIRMADO");

        citaInputDTO = new CitaInputDTO();
        citaInputDTO.setPacienteId(1L);
        citaInputDTO.setDoctorId(2L);
        citaInputDTO.setHorarioId(3L);
        citaInputDTO.setEstadoId(1L);
        citaInputDTO.setFecha(LocalDate.now());
        citaInputDTO.setMotivo("Consulta de Control");

        citaFinal = new Cita();
        citaFinal.setId(1L);
        citaFinal.setPacienteId(1L);
        citaFinal.setDoctorId(2L);
        citaFinal.setHorarioId(3L);
        citaFinal.setEstadoId(1L);
        citaFinal.setFecha(LocalDate.now());
        citaFinal.setMotivo("Consulta de Control");
    }

    // ==========================================
    // TESTS BÁSICOS (MANTENIDOS)
    // ==========================================

    @Test
    @DisplayName("GET /api/v1/citas - Debería retornar 200 OK y la lista de citas")
    void testEndpointListarCitas() throws Exception {
        when(citaService.listarDetalladas()).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1))
                .andExpect(jsonPath("$[0].motivo").value("Consulta de Control"))
                .andExpect(jsonPath("$[0].estado").value("CONFIRMADO"));
    }

    @Test
    @DisplayName("GET /api/v1/citas/{id} - Debería retornar 200 OK cuando la cita existe")
    void testEndpointBuscarPorIdExitoso() throws Exception {
        when(citaService.obtenerCitaDetallada(1L)).thenReturn(citaDetalleDTO);

        mockMvc.perform(get("/api/v1/citas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCita").value(1))
                .andExpect(jsonPath("$.motivo").value("Consulta de Control"));
    }

    @Test
    @DisplayName("GET /api/v1/citas/{id} - Debería retornar 404 NOT FOUND gestionado por el handler global")
    void testEndpointBuscarPorIdNoEncontrado() throws Exception {
        when(citaService.obtenerCitaDetallada(99L))
                .thenThrow(new CitaNotFoundException("La cita médica con el ID 99 no existe."));

        mockMvc.perform(get("/api/v1/citas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Recurso no encontrado"));
    }

    @Test
    @DisplayName("POST /api/v1/citas - Debería registrar una cita y retornar 201 CREATED")
    void testEndpointAgendarCita() throws Exception {
        when(citaMapper.toEntity(any(CitaDTO.class))).thenReturn(citaFinal);
        when(citaService.guardar(any(Cita.class))).thenReturn(citaFinal);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(citaInputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.motivo").value("Consulta de Control"));
    }

    @Test
    @DisplayName("DELETE /api/v1/citas/{id} - Debería eliminar la cita y retornar 204 NO CONTENT")
    void testEndpointEliminarCita() throws Exception {
        doNothing().when(citaService).eliminar(1L);

        mockMvc.perform(delete("/api/v1/citas/1"))
                .andExpect(status().isNoContent());
    }

    // ==========================================
    // 🎯 NUEVOS TESTS: ENDPOINTS PERSONALIZADOS
    // ==========================================

    @Test
    @DisplayName("GET /api/v1/citas/estado/{estadoId} - Debería retornar 200 OK y la lista filtrada por estado")
    void testEndpointBuscarPorEstado() throws Exception {
        when(citaService.listarPorEstado(1L)).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas/estado/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1))
                .andExpect(jsonPath("$[0].estado").value("CONFIRMADO"));
    }

    @Test
    @DisplayName("GET /api/v1/citas/hoy - Debería retornar 200 OK y las citas programadas para la fecha actual")
    void testEndpointBuscarCitasDeHoy() throws Exception {
        when(citaService.listarCitasDeHoy()).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas/hoy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1))
                .andExpect(jsonPath("$[0].motivo").value("Consulta de Control"));
    }

    @Test
    @DisplayName("GET /api/v1/citas/paciente/{pacienteId} - Debería retornar 200 OK y el historial de citas de ese paciente")
    void testEndpointBuscarPorPaciente() throws Exception {
        when(citaService.listarPorPaciente(2L)).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas/paciente/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/citas/doctor/{doctorId}/proximas - Debería retornar 200 OK y la agenda futura del médico")
    void testEndpointBuscarProximasDeDoctor() throws Exception {
        when(citaService.listarProximasDeDoctor(3L)).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas/doctor/3/proximas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/citas/rango?inicio=...&fin=... - Debería retornar 200 OK y filtrar citas por rango cronológico")
    void testEndpointBuscarPorRango() throws Exception {
        LocalDate inicio = LocalDate.now().minusDays(5);
        LocalDate fin = LocalDate.now().plusDays(5);

        when(citaService.listarPorRangoFechas(inicio, fin)).thenReturn(List.of(citaDetalleDTO));

        mockMvc.perform(get("/api/v1/citas/rango")
                        .param("inicio", inicio.toString())
                        .param("fin", fin.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCita").value(1));
    }
}