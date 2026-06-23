package dc.duoc.historial_service;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.DTO.HistorialDetalleDTO;
import dc.duoc.historial_service.clients.PacienteFeignClient;
import dc.duoc.historial_service.exception.HistorialNotFoundException;
import dc.duoc.historial_service.mapper.HistorialMapper;
import dc.duoc.historial_service.model.Historial;
import dc.duoc.historial_service.repository.HistorialRepository;
import dc.duoc.historial_service.service.HistorialService; // Import explícito
import dc.duoc.historial_service.service.TipoAtencionService; // Import explícito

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
@DisplayName("Pruebas unitarias completas para HistorialService")
class HistorialServiceTest {

    @Mock
    private HistorialRepository historialRepository;

    @Mock
    private HistorialMapper historialMapper;

    @Mock
    private TipoAtencionService tipoAtencionService;

    @Mock
    private PacienteFeignClient pacienteFeignClient;

    @InjectMocks
    private HistorialService historialService;

    private Historial historial;
    private HistorialDTO historialDTO;
    private Map<String, Object> pacienteMockMap;

    @BeforeEach
    void setUp() {
        historial = new Historial();
        historial.setId(1L);
        historial.setPacienteId(50L);
        historial.setFecha(LocalDate.of(2026, 6, 21));
        historial.setDiagnostico("Gripe común");
        historial.setTratamiento("Reposo y Paracetamol");
        historial.setTipoAtencionId(3L);

        historialDTO = new HistorialDTO();
        historialDTO.setId(1L);
        historialDTO.setPacienteId(50L);
        historialDTO.setFecha(LocalDate.of(2026, 6, 21));
        historialDTO.setDiagnostico("Gripe común");
        historialDTO.setTratamiento("Reposo y Paracetamol");
        historialDTO.setTipoAtencionId(3L);

        pacienteMockMap = new HashMap<>();
        pacienteMockMap.put("nombres", "Juan");
        pacienteMockMap.put("apellidos", "Pérez");
    }

    private void simularFlujoDetalleExitoso() {
        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));
        when(tipoAtencionService.obtenerNombreTipo(3L)).thenReturn("Consulta General");
        when(pacienteFeignClient.obtenerPacientePorId(50L)).thenReturn(ResponseEntity.ok(pacienteMockMap));
    }

    @Test
    @DisplayName("Debe listar todos los historiales detallados")
    void listarDetallados_deberiaRetornarListaDeDetalles() {
        when(historialRepository.findAll()).thenReturn(List.of(historial));
        simularFlujoDetalleExitoso();

        List<HistorialDetalleDTO> resultado = historialService.listarDetallados();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        verify(historialRepository).findAll();
    }

    @Test
    @DisplayName("Debe buscar un historial por ID de forma segura")
    void obtenerHistorialDetalladoSeguro_cuandoExiste_deberiaRetornarHistorialDetalle() {
        simularFlujoDetalleExitoso();

        HistorialDetalleDTO resultado = historialService.obtenerHistorialDetalladoSeguro(1L);

        assertNotNull(resultado);
        assertEquals("Juan Pérez", resultado.getNombrePaciente());
        verify(historialRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar HistorialNotFoundException cuando el ID no existe")
    void obtenerHistorialDetalladoSeguro_cuandoNoExiste_deberiaLanzarHistorialNotFoundException() {
        when(historialRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HistorialNotFoundException.class, () -> historialService.obtenerHistorialDetalladoSeguro(99L));
        verify(historialRepository).findById(99L);
    }

    @Test
    @DisplayName("Debe guardar un historial clínico correctamente")
    void guardarSeguro_deberiaGuardarHistorialExitosamente() {
        when(historialMapper.toEntity(any(HistorialDTO.class))).thenReturn(historial);
        when(historialRepository.save(any(Historial.class))).thenReturn(historial);
        when(historialMapper.toDTO(any(Historial.class))).thenReturn(historialDTO);

        HistorialDTO resultado = historialService.guardarSeguro(historialDTO);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("Debe actualizar un historial clínico si existe")
    void actualizarSeguro_cuandoExiste_deberiaActualizarYRetornarDTO() {
        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));
        when(historialMapper.toEntity(any(HistorialDTO.class))).thenReturn(historial);
        when(historialRepository.save(any(Historial.class))).thenReturn(historial);
        when(historialMapper.toDTO(any(Historial.class))).thenReturn(historialDTO);

        HistorialDTO resultado = historialService.actualizarSeguro(1L, historialDTO);

        assertNotNull(resultado);
        verify(historialRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar HistorialNotFoundException al intentar actualizar un ID que no existe")
    void actualizarSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(historialRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HistorialNotFoundException.class, () -> historialService.actualizarSeguro(99L, historialDTO));
    }

    @Test
    @DisplayName("Debe eliminar un historial por su ID si existe")
    void eliminar_deberiaInvocarDeleteByIdEnRepository() {
        when(historialRepository.findById(1L)).thenReturn(Optional.of(historial));
        doNothing().when(historialRepository).deleteById(1L);

        historialService.eliminarSeguro(1L);

        verify(historialRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Debe buscar historiales asociados a un Paciente ID")
    void buscarPorPacienteId_deberiaRetornarLista() {
        when(historialRepository.findByPacienteId(50L)).thenReturn(List.of(historial));
        simularFlujoDetalleExitoso();

        List<HistorialDetalleDTO> resultado = historialService.buscarPorPacienteId(50L);

        assertNotNull(resultado);
        verify(historialRepository).findByPacienteId(50L);
    }

    @Test
    @DisplayName("Debe buscar por palabra clave de Diagnóstico")
    void buscarPorDiagnostico_deberiaRetornarLista() {
        when(historialRepository.findByDiagnosticoContainingIgnoreCase("Gripe")).thenReturn(List.of(historial));
        simularFlujoDetalleExitoso();

        List<HistorialDetalleDTO> resultado = historialService.buscarPorDiagnostico("Gripe");

        assertNotNull(resultado);
        verify(historialRepository).findByDiagnosticoContainingIgnoreCase("Gripe");
    }

    @Test
    @DisplayName("Debe buscar por palabra clave de Tratamiento")
    void buscarPorTratamientoCritico_deberiaRetornarLista() {
        when(historialRepository.findByTratamientoContainingIgnoreCase("Paracetamol")).thenReturn(List.of(historial));
        simularFlujoDetalleExitoso();

        List<HistorialDetalleDTO> resultado = historialService.buscarPorTratamientoCritico("Paracetamol");

        assertNotNull(resultado);
        verify(historialRepository).findByTratamientoContainingIgnoreCase("Paracetamol");
    }

    @Test
    @DisplayName("Debe filtrar historiales por Tipo de Atención ID")
    void buscarPorTipoAtencionId_deberiaRetornarLista() {
        when(historialRepository.findByTipoAtencionId(3L)).thenReturn(List.of(historial));
        simularFlujoDetalleExitoso();

        List<HistorialDetalleDTO> resultado = historialService.buscarPorTipoAtencionId(3L);

        assertNotNull(resultado);
        verify(historialRepository).findByTipoAtencionId(3L);
    }
}