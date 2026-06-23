package dc.duoc.facturacion_service.service;

import dc.duoc.facturacion_service.model.EstadoPago;
import dc.duoc.facturacion_service.repository.EstadoPagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadoPagoService {

    @Autowired
    private EstadoPagoRepository estadoPagoRepository;

    public String obtenerNombreEstado(Long id) {
        return estadoPagoRepository.findById(id)
                .map(EstadoPago::getNombre)
                .orElse("DESCONOCIDO");
    }
}