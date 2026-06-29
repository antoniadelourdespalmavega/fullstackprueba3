package dc.duoc.especialidad_service.service;

import dc.duoc.especialidad_service.model.CategoriaEspecialidad;
import dc.duoc.especialidad_service.repository.CategoriaEspecialidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoriaEspecialidadService {

    @Autowired
    private CategoriaEspecialidadRepository categoriaEspecialidadRepository;

    public String obtenerNombreCategoria(Long id) {
        return categoriaEspecialidadRepository.findById(id)
                .map(CategoriaEspecialidad::getNombre)
                .orElse("SIN CATEGORÍA");
    }
}