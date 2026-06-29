package dc.duoc.especialidad_service;

import dc.duoc.especialidad_service.DTO.EspecialidadDTO;
import dc.duoc.especialidad_service.DTO.EspecialidadDetalleDTO;
import dc.duoc.especialidad_service.mapper.EspecialidadMapper;
import dc.duoc.especialidad_service.model.Especialidad;
import dc.duoc.especialidad_service.service.EspecialidadService;
import dc.duoc.especialidad_service.controller.EspecialidadController;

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

@DisplayName("Pruebas en la capa Controller de Especialidades (Modo Standalone)")
class EspecialidadControllerTest {

    private MockMvc mockMvc;

    @Mock
    private EspecialidadService especialidadService;

    @Mock
    private EspecialidadMapper especialidadMapper;

    @InjectMocks
    private EspecialidadController especialidadController;

    private ObjectMapper objectMapper;
    private EspecialidadDetalleDTO especialidadDetalleDTO;
    private EspecialidadDTO especialidadDTO;
    private Especialidad especialidadFinal;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        this.mockMvc = MockMvcBuilders.standaloneSetup(especialidadController).build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        especialidadDetalleDTO = new EspecialidadDetalleDTO();
        especialidadDetalleDTO.setId(1L);
        especialidadDetalleDTO.setNombre("Pediatría");
        especialidadDetalleDTO.setDescripcion("Especialidad médica infantil");
        especialidadDetalleDTO.setNombreCategoria("Medicina General");

        especialidadDTO = new EspecialidadDTO();
        especialidadDTO.setId(1L);
        especialidadDTO.setNombre("Pediatría");
        especialidadDTO.setDescripcion("Especialidad médica infantil");
        especialidadDTO.setCategoriaId(1L);

        especialidadFinal = new Especialidad();
        especialidadFinal.setId(1L);
        especialidadFinal.setNombre("Pediatría");
        especialidadFinal.setDescripcion("Especialidad médica infantil");
        especialidadFinal.setCategoriaId(1L);
    }

    @Test
    @DisplayName("GET /api/v1/especialidades - Debería retornar 200 OK y la lista de especialidades")
    void testEndpointListarEspecialidades() throws Exception {
        when(especialidadService.listarTodasDetalladas()).thenReturn(List.of(especialidadDetalleDTO));
        mockMvc.perform(get("/api/v1/especialidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Pediatría"))
                .andExpect(jsonPath("$[0].nombreCategoria").value("Medicina General"));
    }

    @Test
    @DisplayName("POST /api/v1/especialidades - Debería registrar una especialidad y retornar 201 CREATED")
    void testEndpointGuardarEspecialidad() throws Exception {
        // 🔄 Sincronizado para usar EspecialidadDTO.class
        when(especialidadMapper.toEntity(any(EspecialidadDTO.class))).thenReturn(especialidadFinal);
        when(especialidadService.guardarSeguro(any(Especialidad.class))).thenReturn(especialidadFinal);

        mockMvc.perform(post("/api/v1/especialidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(especialidadDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Pediatría"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/v1/especialidades/{id} - Debería retornar 204 NO CONTENT")
    void testEndpointEliminarEspecialidad() throws Exception {
        when(especialidadService.buscarPorIdSeguro(1L)).thenReturn(especialidadFinal);
        doNothing().when(especialidadService).eliminar(1L);

        mockMvc.perform(delete("/api/v1/especialidades/1"))
                .andExpect(status().isNoContent());
    }
}