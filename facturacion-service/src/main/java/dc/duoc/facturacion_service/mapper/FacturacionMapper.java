package dc.duoc.facturacion_service.mapper;

import dc.duoc.facturacion_service.DTO.FacturacionDTO;
import dc.duoc.facturacion_service.model.Facturacion;
import org.springframework.stereotype.Component;

@Component
public class FacturacionMapper {

    public FacturacionDTO toDTO(Facturacion factura) {
        if (factura == null) return null;
        FacturacionDTO dto = new FacturacionDTO();
        dto.setId(factura.getId());
        dto.setCitaId(factura.getCitaId());
        dto.setMonto(factura.getMonto());
        dto.setEstadoPagoId(factura.getEstadoPagoId());
        dto.setFechaEmision(factura.getFechaEmision());
        return dto;
    }

    public Facturacion toEntity(FacturacionDTO dto) {
        if (dto == null) return null;
        Facturacion factura = new Facturacion();
        factura.setId(dto.getId());
        factura.setCitaId(dto.getCitaId());
        factura.setMonto(dto.getMonto());
        factura.setEstadoPagoId(dto.getEstadoPagoId());
        factura.setFechaEmision(dto.getFechaEmision());
        return factura;
    }
}