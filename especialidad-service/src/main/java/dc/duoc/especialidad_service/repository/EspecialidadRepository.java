package dc.duoc.especialidad_service.repository;

import dc.duoc.especialidad_service.model.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {

    Optional<Especialidad> findByNombreIgnoreCase(String nombre);

    // 🆕 CONSULTA 1: Buscar todas las especialidades por Categoría ID
    List<Especialidad> findByCategoriaId(Long categoriaId);

    // 🆕 CONSULTA 2: Filtrar especialidades que empiecen por una letra específica
    List<Especialidad> findByNombreStartingWithIgnoreCase(String letra);

    // 🆕 CONSULTA 3: Obtener todas las especialidades ordenadas alfabéticamente A-Z
    List<Especialidad> findAllByOrderByNombreAsc();
}