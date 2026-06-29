package dc.duoc.paciente_service.service;

import dc.duoc.paciente_service.model.PacienteGenero;
import dc.duoc.paciente_service.repository.PacienteGeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PacienteGeneroService {

    @Autowired
    private PacienteGeneroRepository pacienteGeneroRepository;

    public String obtenerNombreGenero(Long id) {
        return pacienteGeneroRepository.findById(id)
                .map(PacienteGenero::getNombre)
                .orElse("NO ESPECIFICADO");
    }
}