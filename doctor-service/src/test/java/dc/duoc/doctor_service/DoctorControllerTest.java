package dc.duoc.doctor_service;

import dc.duoc.doctor_service.DTO.DoctorDTO;
import dc.duoc.doctor_service.DTO.DoctorDetalleDTO;
import dc.duoc.doctor_service.mapper.DoctorMapper;
import dc.duoc.doctor_service.model.Doctor;
import dc.duoc.doctor_service.service.DoctorService;
import dc.duoc.doctor_service.controller.DoctorController;
import dc.duoc.doctor_service.exception.GlobalExceptionHandler;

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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pruebas en la capa Controller de Doctores (Modo Standalone)")
class DoctorControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DoctorService doctorService;

    @Mock
    private DoctorMapper doctorMapper;

    @InjectMocks
    private DoctorController doctorController;

    private ObjectMapper objectMapper;
    private DoctorDetalleDTO doctorDetalleDTO;
    private DoctorDTO doctorDTO;
    private Doctor doctorFinal;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 🔄 Acoplamos el GlobalExceptionHandler al entorno de pruebas Standalone para que procese las excepciones mapeadas
        this.mockMvc = MockMvcBuilders.standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        doctorDetalleDTO = new DoctorDetalleDTO();
        doctorDetalleDTO.setId(1L);
        doctorDetalleDTO.setNombres("Carlos");
        doctorDetalleDTO.setApellidos("Aránguiz");
        doctorDetalleDTO.setTelefono("+56912345678");
        doctorDetalleDTO.setCorreo("carlos@clinica.cl");
        doctorDetalleDTO.setNumeroColegiado("COL-99999");

        doctorDTO = new DoctorDTO();
        doctorDTO.setNombres("Carlos");
        doctorDTO.setApellidos("Aránguiz");
        doctorDTO.setEspecialidadId(1L);
        doctorDTO.setTelefono("+56912345678");
        doctorDTO.setCorreo("carlos@clinica.cl");
        doctorDTO.setNumeroColegiado("COL-99999");
        doctorDTO.setEstadoDoctorId(1L);

        doctorFinal = new Doctor();
        doctorFinal.setId(1L);
        doctorFinal.setNombres("Carlos");
        doctorFinal.setApellidos("Aránguiz");
        doctorFinal.setEspecialidadId(1L);
        doctorFinal.setTelefono("+56912345678");
        doctorFinal.setCorreo("carlos@clinica.cl");
        doctorFinal.setNumeroColegiado("COL-99999");
        doctorFinal.setEstadoDoctorId(1L);
    }

    @Test
    @DisplayName("GET /api/v1/doctores - Debería retornar 200 OK y la lista de doctores")
    void testEndpointListarDoctores() throws Exception {
        when(doctorService.listarDetallados()).thenReturn(List.of(doctorDetalleDTO));

        mockMvc.perform(get("/api/v1/doctores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombres").value("Carlos"))
                .andExpect(jsonPath("$[0].correo").value("carlos@clinica.cl"));
    }

    @Test
    @DisplayName("POST /api/v1/doctores - Debería registrar un doctor y retornar 201 CREATED")
    void testEndpointGuardarDoctor() throws Exception {
        when(doctorMapper.toEntity(any(DoctorDTO.class))).thenReturn(doctorFinal);
        when(doctorService.guardar(any(Doctor.class))).thenReturn(doctorFinal);

        mockMvc.perform(post("/api/v1/doctores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombres").value("Carlos"))
                .andExpect(jsonPath("$.correo").value("carlos@clinica.cl"));
    }

    @Test
    @DisplayName("DELETE /api/v1/doctores/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminarDoctor() throws Exception {
        doNothing().when(doctorService).eliminar(1L);

        mockMvc.perform(delete("/api/v1/doctores/1"))
                .andExpect(status().isNoContent());
    }
}