package dc.duoc.especialidad_service;

import dc.duoc.especialidad_service.model.Especialidad;
import dc.duoc.especialidad_service.repository.EspecialidadRepository;
import dc.duoc.especialidad_service.service.EspecialidadService; // Import explícito

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias para EspecialidadService")
class EspecialidadServiceTest {

    @Mock
    private EspecialidadRepository especialidadRepository;

    @InjectMocks
    private EspecialidadService especialidadService;

    private Especialidad especialidad;

    @BeforeEach
    void setUp() {
        especialidad = new Especialidad();
        especialidad.setId(1L);
        especialidad.setNombre("Pediatría");
        especialidad.setDescripcion("Especialidad médica infantil");
        especialidad.setCategoriaId(1L);
    }

    @Test
    @DisplayName("Debería guardar una especialidad correctamente cuando el nombre no está duplicado")
    void testGuardarSeguroExitoso() {
        // Arrange
        when(especialidadRepository.findByNombreIgnoreCase("Pediatría")).thenReturn(Optional.empty());
        when(especialidadRepository.save(any(Especialidad.class))).thenReturn(especialidad);

        // Act
        Especialidad resultado = especialidadService.guardarSeguro(especialidad);

        // Assert
        assertNotNull(resultado);
        assertEquals("Pediatría", resultado.getNombre());
        verify(especialidadRepository).findByNombreIgnoreCase("Pediatría");
        verify(especialidadRepository).save(especialidad);
    }

    @Test
    @DisplayName("Debería eliminar una especialidad por ID correctamente")
    void testEliminarEspecialidad() {
        // Act
        especialidadService.eliminar(1L);

        // Assert
        verify(especialidadRepository).deleteById(1L);
    }
}