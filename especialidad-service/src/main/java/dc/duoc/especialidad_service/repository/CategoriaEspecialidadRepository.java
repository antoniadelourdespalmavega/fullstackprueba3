package dc.duoc.especialidad_service.repository;

import dc.duoc.especialidad_service.model.CategoriaEspecialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaEspecialidadRepository extends JpaRepository<CategoriaEspecialidad, Long> {
}