package dc.duoc.facturacion_service;

import dc.duoc.facturacion_service.DTO.FacturacionDTO;
import dc.duoc.facturacion_service.exception.FacturaNotFoundException;
import dc.duoc.facturacion_service.model.Facturacion;
import dc.duoc.facturacion_service.repository.FacturacionRepository;
import dc.duoc.facturacion_service.clients.CitaFeignClient;
import dc.duoc.facturacion_service.service.FacturacionService;
import dc.duoc.facturacion_service.service.EstadoPagoService;
import dc.duoc.facturacion_service.mapper.FacturacionMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Pruebas unitarias para FacturacionService")
class FacturacionServiceTest {

    private FacturacionRepository facturaRepository;
    private EstadoPagoService estadoPagoService;
    private CitaFeignClient clienteFeignParaCitas;
    private FacturacionMapper facturacionMapper;
    private FacturacionService facturacionService;

    private Facturacion factura;
    private FacturacionDTO facturaDTO;

    @BeforeEach
    void setUp() {
        // 1. Inicialización manual de Mocks de forma lineal y segura
        this.facturaRepository = Mockito.mock(FacturacionRepository.class);
        this.estadoPagoService = Mockito.mock(EstadoPagoService.class);
        this.clienteFeignParaCitas = Mockito.mock(CitaFeignClient.class);

        // 2. Instanciamos el Mapper Real
        this.facturacionMapper = new FacturacionMapper();

        // 3. Instanciamos el Servicio Real
        this.facturacionService = new FacturacionService();

        // 4. Inyección controlada mediante Reflection en los campos privados
        ReflectionTestUtils.setField(facturacionService, "facturaRepository", facturaRepository);
        ReflectionTestUtils.setField(facturacionService, "estadoPagoService", estadoPagoService);
        ReflectionTestUtils.setField(facturacionService, "clienteFeignParaCitas", clienteFeignParaCitas);
        ReflectionTestUtils.setField(facturacionService, "facturacionMapper", facturacionMapper);

        // Configuración de los datos del entorno de pruebas
        factura = new Facturacion();
        factura.setId(1L);
        factura.setCitaId(100L);
        factura.setMonto(25000.0);
        factura.setEstadoPagoId(2L);
        factura.setFechaEmision(LocalDate.of(2026, 6, 15));

        // Activamos toDTO removiendo el color gris en tu código base
        facturaDTO = facturacionMapper.toDTO(factura);
    }

    @Test
    @DisplayName("Debe buscar una facturación por ID correctamente cuando existe")
    void buscarPorIdSeguro_cuandoExiste_deberiaRetornarFacturacion() {
        when(facturaRepository.findById(1L)).thenReturn(Optional.of(factura));
        Facturacion resultado = facturacionService.buscarPorIdSeguro(1L);
        assertNotNull(resultado);
        verify(facturaRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar FacturaNotFoundException cuando el ID no existe")
    void buscarPorIdSeguro_cuandoNoExiste_deberiaLanzarFacturaNotFoundException() {
        when(facturaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(FacturaNotFoundException.class, () -> facturacionService.buscarPorIdSeguro(99L));
    }

    @Test
    @DisplayName("Debe guardar y emitir una factura correctamente")
    void guardarSeguro_deberiaGuardarFacturaExitosamente() {
        // Configuramos el Mock para que cuando guarde, retorne la factura simulada
        when(facturaRepository.save(any(Facturacion.class))).thenReturn(factura);

        // Ejecución (Aquí es imposible que dé NullPointerException porque lo inyectamos arriba)
        Facturacion resultado = facturacionService.guardarSeguro(facturaDTO);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(facturaRepository).save(any(Facturacion.class));
    }

    @Test
    @DisplayName("Debe lanzar 404 al buscar por estado si no hay resultados")
    void buscarPorEstado_cuandoEstaVacio_deberiaLanzarNotFoundException() {
        when(facturaRepository.findByEstadoPagoId(3L)).thenReturn(Collections.emptyList());
        assertThrows(FacturaNotFoundException.class, () -> facturacionService.buscarPorEstado(3L));
    }

    @Test
    @DisplayName("Debe lanzar 404 al listar montos altos si no hay resultados")
    void listarMontosAltos_cuandoEstaVacio_deberiaLanzarNotFoundException() {
        when(facturaRepository.findByMontoGreaterThan(50000.0)).thenReturn(Collections.emptyList());
        assertThrows(FacturaNotFoundException.class, () -> facturacionService.listarMontosAltos(50000.0));
    }

    @Test
    @DisplayName("Debe eliminar una facturación por ID correctamente")
    void eliminar_deberiaInvocarDeleteEnElRepository() {
        doNothing().when(facturaRepository).deleteById(1L);
        facturacionService.eliminar(1L);
        verify(facturaRepository).deleteById(1L);
    }
}