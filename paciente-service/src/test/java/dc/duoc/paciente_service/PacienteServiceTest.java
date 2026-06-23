package dc.duoc.paciente_service;

import dc.duoc.paciente_service.DTO.PacienteDTO;
import dc.duoc.paciente_service.DTO.PacienteDetalleDTO;
import dc.duoc.paciente_service.exception.PacienteNotFoundException;
import dc.duoc.paciente_service.mapper.PacienteMapper;
import dc.duoc.paciente_service.model.Paciente;
import dc.duoc.paciente_service.repository.PacienteRepository;
import dc.duoc.paciente_service.service.PacienteService;
import dc.duoc.paciente_service.service.PacienteGeneroService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias completas para PacienteService")
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private PacienteGeneroService pacienteGeneroService;

    @Mock
    private PacienteMapper pacienteMapper;

    @InjectMocks
    private PacienteService pacienteService;

    private Paciente paciente;
    private PacienteDTO pacienteDTO;

    @BeforeEach
    void setUp() {
        paciente = new Paciente();
        paciente.setId(1L);
        paciente.setRut("12345678-9");
        paciente.setNombres("Juan");
        paciente.setApellidos("Pérez");
        paciente.setEdad(30);
        paciente.setTelefono("+56912345678");
        paciente.setPacienteGeneroId(1L);

        pacienteDTO = new PacienteDTO(1L, "12345678-9", "Juan", "Pérez", 1L, 30, "+56912345678");
    }

    private void simularTraduccionGeneroExitosa() {
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");
    }

    @Test
    @DisplayName("Debe buscar un paciente por ID correctamente cuando existe")
    void buscarPorIdSeguro_cuandoExiste_deberiaRetornarPacienteDetalle() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");

        PacienteDetalleDTO resultado = pacienteService.buscarPorIdSeguro(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Masculino", resultado.getGenero());
        verify(pacienteRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar PacienteNotFoundException cuando el ID no existe")
    void buscarPorIdSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PacienteNotFoundException.class, () -> pacienteService.buscarPorIdSeguro(99L));
    }

    @Test
    @DisplayName("Debe listar todos los pacientes demográficos de forma segura")
    void listarSeguro_deberiaRetornarListaDeDetalles() {
        when(pacienteRepository.findAll()).thenReturn(List.of(paciente));
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");

        List<PacienteDetalleDTO> resultado = pacienteService.listarSeguro();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        verify(pacienteRepository).findAll();
    }

    @Test
    @DisplayName("Debe guardar un paciente correctamente")
    void guardarSeguro_deberiaGuardarExitosamente() {
        when(pacienteMapper.toEntity(any(PacienteDTO.class))).thenReturn(paciente);
        when(pacienteRepository.save(any(Paciente.class))).thenReturn(paciente);
        when(pacienteMapper.toDTO(any(Paciente.class))).thenReturn(pacienteDTO);

        PacienteDTO resultado = pacienteService.guardarSeguro(pacienteDTO);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(pacienteRepository).save(any(Paciente.class));
    }

    @Test
    @DisplayName("Debe actualizar un paciente si existe en el sistema")
    void actualizarSeguro_cuandoExiste_deberiaActualizarYRetornarDTO() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(pacienteMapper.toEntity(any(PacienteDTO.class))).thenReturn(paciente);
        when(pacienteRepository.save(any(Paciente.class))).thenReturn(paciente);
        when(pacienteMapper.toDTO(any(Paciente.class))).thenReturn(pacienteDTO);

        PacienteDTO resultado = pacienteService.actualizarSeguro(1L, pacienteDTO);

        assertNotNull(resultado);
        verify(pacienteRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar PacienteNotFoundException al intentar actualizar un ID inexistente")
    void actualizarSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PacienteNotFoundException.class, () -> pacienteService.actualizarSeguro(99L, pacienteDTO));
    }

    @Test
    @DisplayName("Debe eliminar un paciente por ID correctamente si existe")
    void eliminarSeguro_cuandoExiste_deberiaInvocarDeleteById() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        doNothing().when(pacienteRepository).deleteById(1L);

        pacienteService.eliminarSeguro(1L);

        verify(pacienteRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Debe buscar un paciente por su RUT de forma indexada")
    void buscarPorRut_cuandoExiste_deberiaRetornarDetalle() {
        when(pacienteRepository.findByRutIgnoreCase("12345678-9")).thenReturn(Optional.of(paciente));
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");

        PacienteDetalleDTO resultado = pacienteService.buscarPorRut("12345678-9");

        assertNotNull(resultado);
        assertEquals("12345678-9", resultado.getRut());
        verify(pacienteRepository).findByRutIgnoreCase("12345678-9");
    }

    @Test
    @DisplayName("Debe listar pacientes filtrados por un Género ID")
    void listarPorGenero_deberiaRetornarLista() {
        when(pacienteRepository.findByPacienteGeneroId(1L)).thenReturn(List.of(paciente));
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");

        List<PacienteDetalleDTO> resultado = pacienteService.listarPorGenero(1L);

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        verify(pacienteRepository).findByPacienteGeneroId(1L);
    }

    @Test
    @DisplayName("Debe buscar pacientes mediante coincidencias en el Apellido")
    void buscarPorApellido_deberiaRetornarLista() {
        when(pacienteRepository.findByApellidosContainingIgnoreCase("Pérez")).thenReturn(List.of(paciente));
        when(pacienteGeneroService.obtenerNombreGenero(1L)).thenReturn("Masculino");

        List<PacienteDetalleDTO> resultado = pacienteService.buscarPorApellido("Pérez");

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        verify(pacienteRepository).findByApellidosContainingIgnoreCase("Pérez");
    }
}
