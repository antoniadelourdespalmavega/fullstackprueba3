package dc.duoc.historial_service.service;

import dc.duoc.historial_service.model.TipoAtencion;
import dc.duoc.historial_service.repository.TipoAtencionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TipoAtencionService {

    @Autowired
    private TipoAtencionRepository tipoAtencionRepository;

    public String obtenerNombreTipo(Long id) {
        return tipoAtencionRepository.findById(id)
                .map(TipoAtencion::getNombre)
                .orElse("ATENCIÓN NO CLASIFICADA");
    }
}