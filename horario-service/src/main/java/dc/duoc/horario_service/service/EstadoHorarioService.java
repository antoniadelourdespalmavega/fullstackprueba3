package dc.duoc.horario_service.service;

import dc.duoc.horario_service.model.EstadoHorario;
import dc.duoc.horario_service.repository.EstadoHorarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadoHorarioService {

    @Autowired
    private EstadoHorarioRepository estadoHorarioRepository;

    public String obtenerNombreEstado(Long id) {
        return estadoHorarioRepository.findById(id)
                .map(EstadoHorario::getNombre)
                .orElse("ESTADO DESCONOCIDO");
    }
}