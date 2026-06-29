package dc.duoc.cita_service;

import dc.duoc.cita_service.DTO.CitaDetalleDTO;
import dc.duoc.cita_service.clients.DoctorFeignClient;
import dc.duoc.cita_service.clients.HorarioFeignClient;
import dc.duoc.cita_service.clients.PacienteFeignClient;
import dc.duoc.cita_service.model.Cita;
import dc.duoc.cita_service.repository.CitaRepository;
import dc.duoc.cita_service.exception.CitaNotFoundException;
import dc.duoc.cita_service.service.CitaService;
import dc.duoc.cita_service.service.EstadoCitaService;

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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias para CitaService")
public class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private PacienteFeignClient pacienteFeignClient;

    @Mock
    private DoctorFeignClient doctorFeignClient;

    @Mock
    private HorarioFeignClient horarioFeignClient;

    @Mock
    private EstadoCitaService estadoCitaService;

    @InjectMocks
    private CitaService citaService;

    private Cita citaPrueba;
    private Map<String, Object> mockPaciente;
    private Map<String, Object> mockDoctor;
    private Map<String, Object> mockHorario;

    @BeforeEach
    public void setUp() {
        citaPrueba = new Cita();
        citaPrueba.setId(1L);
        citaPrueba.setPacienteId(10L);
        citaPrueba.setDoctorId(5L);
        citaPrueba.setHorarioId(2L);
        citaPrueba.setEstadoId(1L);
        citaPrueba.setFecha(LocalDate.now());
        citaPrueba.setMotivo("Dolor de cabeza agudo");

        mockPaciente = new HashMap<>();
        mockPaciente.put("nombres", "Juan");
        mockPaciente.put("apellidos", "Pérez");

        mockDoctor = new HashMap<>();
        mockDoctor.put("nombres", "Claudio");
        mockDoctor.put("apellidos", "Bravo");

        mockHorario = new HashMap<>();
        mockHorario.put("diaSemana", "Lunes");
        mockHorario.put("horaInicio", "09:00");
        mockHorario.put("horaFin", "09:30");
    }

    // ==========================================
    // TESTS BASE (MANTENIDOS)
    // ==========================================

    @Test
    @DisplayName("Debe obtener la cita detallada resolviendo los clientes Feign correctamente")
    void testObtenerCitaDetalladaExitosa() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(citaPrueba));
        when(estadoCitaService.obtenerNombreEstado(1L)).thenReturn("Agendada");
        when(pacienteFeignClient.obtenerPacientePorId(10L)).thenReturn(ResponseEntity.ok(mockPaciente));
        when(doctorFeignClient.obtenerDoctorPorId(5L)).thenReturn(ResponseEntity.ok(mockDoctor));
        when(horarioFeignClient.obtenerHorarioPorId(2L)).thenReturn(ResponseEntity.ok(mockHorario));

        CitaDetalleDTO resultado = citaService.obtenerCitaDetallada(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCita());
        assertEquals("Juan Pérez", resultado.getNombrePaciente());
        assertEquals("Claudio Bravo", resultado.getNombreDoctor());
        assertTrue(resultado.getDetalleHorario().contains("Lunes"));
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException cuando el Paciente no existe en el microservicio externo (Feign 404)")
    void testObtenerCitaDetallada_cuandoPacienteNoExisteEnFeign_deberiaLanzarCitaNotFoundException() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(citaPrueba));
        when(estadoCitaService.obtenerNombreEstado(1L)).thenReturn("Agendada");

        feign.Request request = feign.Request.create(feign.Request.HttpMethod.GET, "/api/v1/pacientes/10", Map.of(), null, new feign.RequestTemplate());
        when(pacienteFeignClient.obtenerPacientePorId(10L))
                .thenThrow(new feign.FeignException.NotFound("Paciente no encontrado", request, null, null));

        assertThrows(CitaNotFoundException.class, () -> {
            citaService.obtenerCitaDetallada(1L);
        });
    }

    @Test
    @DisplayName("Debe guardar una cita correctamente")
    void testGuardarCita() {
        when(citaRepository.save(any(Cita.class))).thenReturn(citaPrueba);

        Cita guardada = citaService.guardar(citaPrueba);

        assertNotNull(guardada);
        assertEquals(1L, guardada.getId());
        verify(citaRepository, times(1)).save(citaPrueba);
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException al actualizar una cita inexistente")
    void testActualizarCitaNoExisteDeberiaLanzarExcepcion() {
        when(citaRepository.existsById(99L)).thenReturn(false);
        citaPrueba.setId(99L);

        assertThrows(CitaNotFoundException.class, () -> {
            citaService.actualizar(citaPrueba);
        });
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException al intentar eliminar una cita que no existe")
    void testEliminarCitaNoExisteDeberiaLanzarExcepcion() {
        when(citaRepository.existsById(99L)).thenReturn(false);

        assertThrows(CitaNotFoundException.class, () -> {
            citaService.eliminar(99L);
        });
    }

    // ==========================================
    // 🎯 NUEVOS TESTS: FILTROS AVANZADOS Y EXCEPCIONES
    // ==========================================

    private void mockComunParaFeigns() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(citaPrueba));
        when(estadoCitaService.obtenerNombreEstado(1L)).thenReturn("Agendada");
        when(pacienteFeignClient.obtenerPacientePorId(10L)).thenReturn(ResponseEntity.ok(mockPaciente));
        when(doctorFeignClient.obtenerDoctorPorId(5L)).thenReturn(ResponseEntity.ok(mockDoctor));
        when(horarioFeignClient.obtenerHorarioPorId(2L)).thenReturn(ResponseEntity.ok(mockHorario));
    }

    @Test
    @DisplayName("Debe listar citas filtradas por estado de forma correcta")
    void testListarPorEstadoExitoso() {
        when(citaRepository.findByEstadoId(1L)).thenReturn(List.of(citaPrueba));
        mockComunParaFeigns();

        List<CitaDetalleDTO> resultado = citaService.listarPorEstado(1L);

        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException cuando no hay citas para un estado")
    void testListarPorEstadoVacio() {
        when(citaRepository.findByEstadoId(2L)).thenReturn(List.of());

        assertThrows(CitaNotFoundException.class, () -> citaService.listarPorEstado(2L));
    }

    @Test
    @DisplayName("Debe listar las citas programadas para el día de hoy")
    void testListarCitasDeHoyExitoso() {
        when(citaRepository.findByFecha(any(LocalDate.class))).thenReturn(List.of(citaPrueba));
        mockComunParaFeigns();

        List<CitaDetalleDTO> resultado = citaService.listarCitasDeHoy();

        assertFalse(resultado.isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException si no hay citas agendadas hoy")
    void testListarCitasDeHoyVacio() {
        when(citaRepository.findByFecha(any(LocalDate.class))).thenReturn(List.of());

        assertThrows(CitaNotFoundException.class, () -> citaService.listarCitasDeHoy());
    }

    @Test
    @DisplayName("Debe listar citas de un paciente específico de manera detallada")
    void testListarPorPacienteExitoso() {
        when(citaRepository.findByPacienteId(10L)).thenReturn(List.of(citaPrueba));
        mockComunParaFeigns();

        List<CitaDetalleDTO> resultado = citaService.listarPorPaciente(10L);

        assertFalse(resultado.isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException si el paciente no tiene historial")
    void testListarPorPacienteVacio() {
        when(citaRepository.findByPacienteId(99L)).thenReturn(List.of());

        assertThrows(CitaNotFoundException.class, () -> citaService.listarPorPaciente(99L));
    }

    @Test
    @DisplayName("Debe listar las próximas citas asignadas a un doctor")
    void testListarProximasDeDoctorExitoso() {
        when(citaRepository.findByDoctorIdAndFechaGreaterThanEqual(eq(5L), any(LocalDate.class)))
                .thenReturn(List.of(citaPrueba));
        mockComunParaFeigns();

        List<CitaDetalleDTO> resultado = citaService.listarProximasDeDoctor(5L);

        assertFalse(resultado.isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException si el médico no tiene citas futuras")
    void testListarProximasDeDoctorVacio() {
        when(citaRepository.findByDoctorIdAndFechaGreaterThanEqual(eq(5L), any(LocalDate.class)))
                .thenReturn(List.of());

        assertThrows(CitaNotFoundException.class, () -> citaService.listarProximasDeDoctor(5L));
    }

    @Test
    @DisplayName("Debe listar citas comprendidas dentro de un rango de fechas")
    void testListarPorRangoFechasExitoso() {
        LocalDate inicio = LocalDate.now().minusDays(1);
        LocalDate fin = LocalDate.now().plusDays(1);

        when(citaRepository.findByFechaBetween(inicio, fin)).thenReturn(List.of(citaPrueba));
        mockComunParaFeigns();

        List<CitaDetalleDTO> resultado = citaService.listarPorRangoFechas(inicio, fin);

        assertFalse(resultado.isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar CitaNotFoundException si no hay citas en el rango estipulado")
    void testListarPorRangoFechasVacio() {
        LocalDate inicio = LocalDate.now().minusDays(10);
        LocalDate fin = LocalDate.now().minusDays(5);

        when(citaRepository.findByFechaBetween(inicio, fin)).thenReturn(List.of());

        assertThrows(CitaNotFoundException.class, () -> citaService.listarPorRangoFechas(inicio, fin));
    }
}