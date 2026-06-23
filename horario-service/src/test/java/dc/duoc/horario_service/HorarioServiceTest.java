package dc.duoc.horario_service;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.DTO.HorarioDetalleDTO;
import dc.duoc.horario_service.clients.DoctorFeignClient;
import dc.duoc.horario_service.exception.HorarioNotFoundException;
import dc.duoc.horario_service.mapper.HorarioMapper;
import dc.duoc.horario_service.model.Horario;
import dc.duoc.horario_service.repository.HorarioRepository;
import dc.duoc.horario_service.service.HorarioService; // Import explícito
import dc.duoc.horario_service.service.EstadoHorarioService; // Import explícito

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias para HorarioService")
class HorarioServiceTest {

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private HorarioMapper horarioMapper;

    @Mock
    private EstadoHorarioService estadoHorarioService;

    @Mock
    private DoctorFeignClient doctorFeignClient;

    @InjectMocks
    private HorarioService horarioService;

    private Horario horario;
    private HorarioDTO horarioDTO;
    private Map<String, Object> doctorMockMap;

    @BeforeEach
    void setUp() {
        horario = new Horario();
        horario.setId(1L);
        horario.setDoctorId(10L);
        horario.setDiaSemana("Lunes");
        horario.setHoraInicio(LocalTime.of(9, 0));
        horario.setHoraFin(LocalTime.of(13, 0));
        horario.setEstadoHorarioId(1L);

        horarioDTO = new HorarioDTO();
        horarioDTO.setId(1L);
        horarioDTO.setDoctorId(10L);
        horarioDTO.setDiaSemana("Lunes");
        horarioDTO.setHoraInicio(LocalTime.of(9, 0));
        horarioDTO.setHoraFin(LocalTime.of(13, 0));
        horarioDTO.setEstadoHorarioId(1L);

        doctorMockMap = new HashMap<>();
        doctorMockMap.put("nombres", "Gregory");
        doctorMockMap.put("apellidos", "House");
    }

    private void simularFlujoDetalleExitoso() {
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(estadoHorarioService.obtenerNombreEstado(1L)).thenReturn("Disponible");
        when(doctorFeignClient.obtenerDoctorPorId(10L)).thenReturn(ResponseEntity.ok(doctorMockMap));
    }

    @Test
    @DisplayName("Debe obtener un detalle horario seguro completo")
    void obtenerHorarioDetalladoSeguro_cuandoExiste_deberiaRetornarDetalle() {
        simularFlujoDetalleExitoso();

        HorarioDetalleDTO resultado = horarioService.obtenerHorarioDetalladoSeguro(1L);

        assertNotNull(resultado);
        assertEquals("Dr/Dra. Gregory House", resultado.getNombreDoctor());
        verify(horarioRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar HorarioNotFoundException si el ID del horario no existe")
    void obtenerHorarioDetalladoSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HorarioNotFoundException.class, () -> horarioService.obtenerHorarioDetalladoSeguro(99L));
    }

    @Test
    @DisplayName("Debe listar todos los horarios de forma segura")
    void listarSeguro_deberiaRetornarListaDetallada() {
        when(horarioRepository.findAll()).thenReturn(List.of(horario));
        simularFlujoDetalleExitoso();

        List<HorarioDetalleDTO> resultado = horarioService.listarSeguro();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        verify(horarioRepository).findAll();
    }

    @Test
    @DisplayName("Debe guardar un bloque horario de manera exitosa")
    void guardarSeguro_deberiaGuardarCorrectamente() {
        when(horarioMapper.toEntity(any(HorarioDTO.class))).thenReturn(horario);
        when(horarioRepository.save(any(Horario.class))).thenReturn(horario);
        when(horarioMapper.toDTO(any(Horario.class))).thenReturn(horarioDTO);

        HorarioDTO resultado = horarioService.guardarSeguro(horarioDTO);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(horarioRepository).save(any(Horario.class));
    }

    @Test
    @DisplayName("Debe actualizar un horario si este existe en la BD")
    void actualizarSeguro_cuandoExiste_deberiaActualizarYRetornarDTO() {
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(horarioMapper.toEntity(any(HorarioDTO.class))).thenReturn(horario);
        when(horarioRepository.save(any(Horario.class))).thenReturn(horario);
        when(horarioMapper.toDTO(any(Horario.class))).thenReturn(horarioDTO);

        HorarioDTO resultado = horarioService.actualizarSeguro(1L, horarioDTO);

        assertNotNull(resultado);
        verify(horarioRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar HorarioNotFoundException al intentar actualizar un ID inexistente")
    void actualizarSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HorarioNotFoundException.class, () -> horarioService.actualizarSeguro(99L, horarioDTO));
    }

    @Test
    @DisplayName("Debe eliminar físicamente un registro si este existe")
    void eliminarSeguro_cuandoExiste_deberiaInvocarDeleteById() {
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        doNothing().when(horarioRepository).deleteById(1L);

        horarioService.eliminarSeguro(1L);

        verify(horarioRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Debe lanzar HorarioNotFoundException al intentar eliminar un ID inexistente")
    void eliminarSeguro_cuandoNoExiste_deberiaLanzarException() {
        when(horarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(HorarioNotFoundException.class, () -> horarioService.eliminarSeguro(99L));
    }

    @Test
    @DisplayName("Debe buscar y detallar los horarios asociados a un Doctor ID")
    void buscarPorDoctor_deberiaRetornarLista() {
        when(horarioRepository.findByDoctorId(10L)).thenReturn(List.of(horario));
        simularFlujoDetalleExitoso();

        List<HorarioDetalleDTO> resultado = horarioService.buscarPorDoctor(10L);

        assertNotNull(resultado);
        verify(horarioRepository).findByDoctorId(10L);
    }

    @Test
    @DisplayName("Debe buscar y detallar horarios filtrando por día de la semana")
    void buscarPorDia_deberiaRetornarLista() {
        when(horarioRepository.findByDiaSemanaIgnoreCase("Lunes")).thenReturn(List.of(horario));
        simularFlujoDetalleExitoso();

        List<HorarioDetalleDTO> resultado = horarioService.buscarPorDia("Lunes");

        assertNotNull(resultado);
        verify(horarioRepository).findByDiaSemanaIgnoreCase("Lunes");
    }

    @Test
    @DisplayName("Debe listar de manera detallada solo los horarios disponibles (Estado ID = 1)")
    void listarDisponibles_deberiaRetornarLista() {
        when(horarioRepository.findByEstadoHorarioId(1L)).thenReturn(List.of(horario));
        simularFlujoDetalleExitoso();

        List<HorarioDetalleDTO> resultado = horarioService.listarDisponibles();

        assertNotNull(resultado);
        verify(horarioRepository).findByEstadoHorarioId(1L);
    }
}