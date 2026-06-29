package dc.duoc.receta_service;

import dc.duoc.receta_service.DTO.RecetaDTO;
import dc.duoc.receta_service.DTO.RecetaDetalleDTO;
import dc.duoc.receta_service.clients.DoctorFeignClient;
import dc.duoc.receta_service.clients.PacienteFeignClient;
import dc.duoc.receta_service.exception.RecetaNotFoundException;
import dc.duoc.receta_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.receta_service.mapper.RecetaMapper;
import dc.duoc.receta_service.model.Receta;
import dc.duoc.receta_service.repository.RecetaRepository;
import dc.duoc.receta_service.service.RecetaService;
import dc.duoc.receta_service.service.TipoRecetaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias robustas para RecetaService")
class RecetaServiceTest {

    @Mock
    private RecetaRepository recetaRepository;

    @Mock
    private PacienteFeignClient pacienteFeignClient;

    @Mock
    private DoctorFeignClient doctorFeignClient;

    @Mock
    private TipoRecetaService tipoRecetaService;

    @Mock
    private RecetaMapper recetaMapper;

    @InjectMocks
    private RecetaService recetaService;

    private Receta receta;
    private RecetaDTO recetaDTO;
    private Map<String, Object> mockPacienteMap;
    private Map<String, Object> mockDoctorMap;

    @BeforeEach
    void setUp() {
        receta = new Receta();
        receta.setId(1L);
        receta.setPacienteId(2L);
        receta.setDoctorId(3L);
        receta.setMedicamento("Paracetamol");
        receta.setDosificacion("500mg cada 8 horas");
        receta.setFecha(LocalDate.now());
        receta.setTipoRecetaId(4L);

        recetaDTO = new RecetaDTO(1L, 2L, 3L, "Paracetamol", "500mg cada 8 horas", 4L, LocalDate.now());

        // Respuestas simuladas de OpenFeign
        mockPacienteMap = new HashMap<>();
        mockPacienteMap.put("nombres", "Juan");
        mockPacienteMap.put("apellidos", "Pérez");

        mockDoctorMap = new HashMap<>();
        mockDoctorMap.put("nombres", "Claudio");
        mockDoctorMap.put("apellidos", "Bravo");
    }

    @Test
    @DisplayName("Debe obtener una receta detallada correctamente resolviendo microservicios externos e internos")
    void obtenerRecetaDetalladaSeguro_cuandoTodoFluye_deberiaRetornarDetalleCompleto() {
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta));
        when(tipoRecetaService.obtenerNombreTipo(4L)).thenReturn("Receta Retenida");
        when(pacienteFeignClient.obtenerPacientePorId(2L)).thenReturn(ResponseEntity.ok(mockPacienteMap));
        when(doctorFeignClient.obtenerDoctorPorId(3L)).thenReturn(ResponseEntity.ok(mockDoctorMap));

        RecetaDetalleDTO resultado = recetaService.obtenerRecetaDetalladaSeguro(1L); // O obtenerRecetaDetalladaSeguro según tu firma exacta

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Receta Retenida", resultado.getTipoReceta());
        assertEquals("Juan Pérez", resultado.getNombrePaciente());
        assertEquals("Dr/Dra. Claudio Bravo", resultado.getNombreDoctor());
        verify(recetaRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar RecetaNotFoundException si el ID de la receta no existe")
    void obtenerRecetaDetalladaSeguro_cuandoNoExiste_deberiaLanzarNotFoundException() {
        when(recetaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecetaNotFoundException.class, () -> recetaService.obtenerRecetaDetalladaSeguro(99L));
    }

    @Test
    @DisplayName("Debe lanzar ServicioExternoNoDisponibleException si el microservicio de Pacientes falla")
    void obtenerRecetaDetalladaSeguro_cuandoFallaPacienteFeign_deberiaLanzarException() {
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta));
        when(tipoRecetaService.obtenerNombreTipo(4L)).thenReturn("Receta Retenida");
        when(pacienteFeignClient.obtenerPacientePorId(2L)).thenThrow(new RuntimeException("Timeout"));

        assertThrows(ServicioExternoNoDisponibleException.class, () -> recetaService.obtenerRecetaDetalladaSeguro(1L));
    }

    @Test
    @DisplayName("Debe guardar una receta médica correctamente")
    void guardarSeguro_deberiaGuardarExitosamente() {
        when(recetaMapper.toEntity(any(RecetaDTO.class))).thenReturn(receta);
        when(recetaRepository.save(any(Receta.class))).thenReturn(receta);
        when(recetaMapper.toDTO(any(Receta.class))).thenReturn(recetaDTO);

        RecetaDTO resultado = recetaService.guardarSeguro(recetaDTO);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(recetaRepository).save(any(Receta.class));
    }

    @Test
    @DisplayName("Debe actualizar una receta médica existente en el sistema")
    void actualizarSeguro_cuandoExiste_deberiaActualizarYRetornarDTO() {
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta));
        when(recetaMapper.toEntity(any(RecetaDTO.class))).thenReturn(receta);
        when(recetaRepository.save(any(Receta.class))).thenReturn(receta);
        when(recetaMapper.toDTO(any(Receta.class))).thenReturn(recetaDTO);

        RecetaDTO resultado = recetaService.actualizarSeguro(1L, recetaDTO);

        assertNotNull(resultado);
        verify(recetaRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe eliminar una receta médica correctamente si existe")
    void eliminarSeguro_cuandoExiste_deberiaEjecutarDeleteById() {
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta));
        doNothing().when(recetaRepository).deleteById(1L);

        recetaService.eliminarSeguro(1L);

        verify(recetaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Debe obtener el historial de recetas filtrado por el ID de un paciente")
    void listarPorPaciente_deberiaRetornarListaDeRecetas() {
        when(recetaRepository.findByPacienteId(2L)).thenReturn(List.of(receta));
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta));
        when(tipoRecetaService.obtenerNombreTipo(4L)).thenReturn("Receta Retenida");
        when(pacienteFeignClient.obtenerPacientePorId(2L)).thenReturn(ResponseEntity.ok(mockPacienteMap));
        when(doctorFeignClient.obtenerDoctorPorId(3L)).thenReturn(ResponseEntity.ok(mockDoctorMap));

        List<RecetaDetalleDTO> resultado = recetaService.listarPorPaciente(2L);

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        verify(recetaRepository).findByPacienteId(2L);
    }
}