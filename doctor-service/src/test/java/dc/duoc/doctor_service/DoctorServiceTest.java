package dc.duoc.doctor_service;

import dc.duoc.doctor_service.DTO.DoctorDetalleDTO;
import dc.duoc.doctor_service.clients.EspecialidadFeignClient;
import dc.duoc.doctor_service.exception.DoctorNotFoundException;
import dc.duoc.doctor_service.mapper.DoctorMapper;
import dc.duoc.doctor_service.model.Doctor;
import dc.duoc.doctor_service.repository.DoctorRepository;
import dc.duoc.doctor_service.service.DoctorService;
import dc.duoc.doctor_service.service.EstadoDoctorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para DoctorService")
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private EspecialidadFeignClient especialidadFeignClient;

    @Mock
    private EstadoDoctorService estadoDoctorService;

    @Mock
    private DoctorMapper doctorMapper;

    @InjectMocks
    private DoctorService doctorService;

    private Doctor doctorSample;
    private DoctorDetalleDTO doctorDetalleDTO;

    @BeforeEach
    void setUp() {
        doctorSample = new Doctor();
        doctorSample.setId(1L);
        doctorSample.setNombres("Juan");
        doctorSample.setApellidos("Pérez");
        doctorSample.setNumeroColegiado("COL-12345");
        doctorSample.setEspecialidadId(2L);
        doctorSample.setEstadoDoctorId(1L);

        doctorDetalleDTO = new DoctorDetalleDTO();
        doctorDetalleDTO.setId(1L);
        doctorDetalleDTO.setNombres("Juan");
        doctorDetalleDTO.setApellidos("Pérez");
        doctorDetalleDTO.setNumeroColegiado("COL-12345");
    }

    @Test
    @DisplayName("Debería obtener un doctor detallado correctamente")
    void testObtenerDoctorDetallado() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctorSample));
        when(doctorMapper.toDetalleDTO(doctorSample)).thenReturn(doctorDetalleDTO);
        when(estadoDoctorService.obtenerNombreEstado(1L)).thenReturn("Activo");

        Map<String, Object> mockEspecialidad = Map.of("nombre", "Cardiología");
        when(especialidadFeignClient.obtenerEspecialidadPorId(2L)).thenReturn(ResponseEntity.ok(mockEspecialidad));

        DoctorDetalleDTO resultado = doctorService.obtenerDoctorDetallado(1L);

        assertNotNull(resultado);
        assertEquals("Juan", resultado.getNombres());
        assertEquals("Activo", resultado.getEstadoDoctor());
        assertEquals("Cardiología", resultado.getNombreEspecialidad());
    }

    @Test
    @DisplayName("Debería lanzar DoctorNotFoundException al buscar un ID inexistente")
    void testObtenerDoctorNotFound() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(DoctorNotFoundException.class, () -> doctorService.obtenerDoctorDetallado(99L));
    }

    @Test
    @DisplayName("Debería lanzar DoctorNotFoundException si listarPorEspecialidad está vacío")
    void testListarPorEspecialidadVacio() {
        when(doctorRepository.findByEspecialidadId(5L)).thenReturn(Collections.emptyList());

        assertThrows(DoctorNotFoundException.class, () -> doctorService.listarPorEspecialidad(5L));
    }

    @Test
    @DisplayName("Debería guardar un doctor correctamente")
    void testGuardarDoctor() {
        when(doctorRepository.save(any(Doctor.class))).thenReturn(doctorSample);

        Doctor guardado = doctorService.guardar(doctorSample);

        assertNotNull(guardado);
        assertEquals("COL-12345", guardado.getNumeroColegiado());
        verify(doctorRepository, times(1)).save(doctorSample);
    }

    @Test
    @DisplayName("Debería eliminar un doctor si existe")
    void testEliminarDoctorExitoso() {
        when(doctorRepository.existsById(1L)).thenReturn(true);
        doNothing().when(doctorRepository).deleteById(1L);

        assertDoesNotThrow(() -> doctorService.eliminar(1L));
        verify(doctorRepository, times(1)).deleteById(1L);
    }
}