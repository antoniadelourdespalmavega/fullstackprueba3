package dc.duoc.doctor_service.service;

import dc.duoc.doctor_service.model.EstadoDoctor;
import dc.duoc.doctor_service.repository.EstadoDoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadoDoctorService {

    @Autowired
    private EstadoDoctorRepository estadoDoctorRepository;

    public String obtenerNombreEstado(Long id) {
        return estadoDoctorRepository.findById(id)
                .map(EstadoDoctor::getNombre)
                .orElse("DESCONOCIDO");
    }
}