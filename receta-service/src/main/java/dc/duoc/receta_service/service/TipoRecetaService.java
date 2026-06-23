package dc.duoc.receta_service.service;

import dc.duoc.receta_service.model.TipoReceta;
import dc.duoc.receta_service.repository.TipoRecetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TipoRecetaService {

    @Autowired
    private TipoRecetaRepository tipoRecetaRepository;

    public String obtenerNombreTipo(Long id) {
        return tipoRecetaRepository.findById(id)
                .map(TipoReceta::getNombre)
                .orElse("TIPO NO ESPECIFICADO");
    }
}