package dc.duoc.facturacion_service.service;

import dc.duoc.facturacion_service.DTO.FacturacionDTO;
import dc.duoc.facturacion_service.DTO.FacturacionDetalleDTO;
import dc.duoc.facturacion_service.clients.CitaFeignClient;
import dc.duoc.facturacion_service.exception.FacturaInvalidaException;
import dc.duoc.facturacion_service.exception.FacturaNotFoundException;
import dc.duoc.facturacion_service.model.Facturacion;
import dc.duoc.facturacion_service.repository.FacturacionRepository;
import dc.duoc.facturacion_service.mapper.FacturacionMapper; // 🆕 Importamos tu mapper
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacturacionService {

    @Autowired
    private FacturacionRepository facturaRepository;

    @Autowired
    private EstadoPagoService estadoPagoService;

    @Autowired
    private CitaFeignClient clienteFeignParaCitas;

    @Autowired
    private FacturacionMapper facturacionMapper; // 🆕 Inyectamos el mapper (Aquí se activa la clase)

    public FacturacionDetalleDTO mapearADetalleDTO(Facturacion factura) {
        FacturacionDetalleDTO dto = new FacturacionDetalleDTO();
        dto.setId(factura.getId());
        dto.setCitaId(factura.getCitaId());
        dto.setMonto(factura.getMonto());
        dto.setFechaEmision(factura.getFechaEmision());

        String nombreEstado = estadoPagoService.obtenerNombreEstado(factura.getEstadoPagoId());
        dto.setEstadoPago(nombreEstado);
        return dto;
    }

    public List<FacturacionDetalleDTO> listar() {
        return facturaRepository.findAll().stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());
    }

    public Facturacion buscarPorIdSeguro(Long id) {
        return facturaRepository.findById(id)
                .orElseThrow(() -> new FacturaNotFoundException("La factura con el ID " + id + " no existe en el sistema."));
    }

    public FacturacionDetalleDTO obtenerDetallePorId(Long id) {
        return mapearADetalleDTO(buscarPorIdSeguro(id));
    }

    public Facturacion guardarSeguro(FacturacionDTO dto) {
        try {
            clienteFeignParaCitas.obtenerCitaPorId(dto.getCitaId());
        } catch (FeignException.NotFound ex) {
            throw new FacturaInvalidaException("No se puede registrar la factura. La cita con ID " + dto.getCitaId() + " no existe.");
        } catch (FeignException ex) {
            throw new FacturaInvalidaException("Error de comunicación con el servicio de citas.");
        }

        // 🔄 Usamos toEntity(dto) del mapper en vez de construir la entidad a mano
        // Esto activa el método 'toEntity' y dejará de estar en gris
        Facturacion factura = facturacionMapper.toEntity(dto);

        if (dto.getFechaEmision() == null) {
            factura.setFechaEmision(LocalDate.now());
        } else {
            factura.setFechaEmision(dto.getFechaEmision());
        }
        return facturaRepository.save(factura);
    }

    public List<FacturacionDetalleDTO> buscarPorEstado(Long estadoPagoId) {
        List<FacturacionDetalleDTO> lista = facturaRepository.findByEstadoPagoId(estadoPagoId).stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());
        if (lista.isEmpty()) {
            throw new FacturaNotFoundException("No se encontraron facturas registradas con el estado de pago ID: " + estadoPagoId);
        }
        return lista;
    }

    public List<FacturacionDetalleDTO> listarMontosAltos(Double minimo) {
        List<FacturacionDetalleDTO> lista = facturaRepository.findByMontoGreaterThan(minimo).stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());
        if (lista.isEmpty()) {
            throw new FacturaNotFoundException("No se encontraron registros de facturación con montos superiores a: $" + minimo);
        }
        return lista;
    }

    public FacturacionDetalleDTO buscarPorCitaId(Long citaId) {
        Facturacion factura = facturaRepository.findByCitaId(citaId)
                .orElseThrow(() -> new FacturaNotFoundException("No se encontró ninguna facturación asociada a la cita ID: " + citaId));
        return mapearADetalleDTO(factura);
    }

    public void eliminar(Long id) {
        facturaRepository.deleteById(id);
    }

    public List<FacturacionDetalleDTO> listarPorFechaEmision(LocalDate fecha) {
        List<FacturacionDetalleDTO> lista = facturaRepository.findByFechaEmision(fecha).stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());
        if (lista.isEmpty()) {
            throw new FacturaNotFoundException("No se encontraron facturas emitidas en la fecha indicada: " + fecha);
        }
        return lista;
    }
}