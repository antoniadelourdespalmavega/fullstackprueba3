package dc.duoc.receta_service.repository;

import dc.duoc.receta_service.model.TipoReceta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoRecetaRepository extends JpaRepository<TipoReceta, Long> {
}