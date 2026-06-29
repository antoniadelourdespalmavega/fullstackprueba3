package dc.duoc.cita_service.service;

import dc.duoc.cita_service.model.EstadoCita;
import dc.duoc.cita_service.repository.EstadoCitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadoCitaService {

    @Autowired
    private EstadoCitaRepository estadoCitaRepository;

    public String obtenerNombreEstado(Long id) {
        return estadoCitaRepository.findById(id)
                .map(EstadoCita::getNombre)
                .orElse("Estado Desconocido");
    }
}