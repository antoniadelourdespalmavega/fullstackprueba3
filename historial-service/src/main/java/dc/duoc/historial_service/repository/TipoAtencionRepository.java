package dc.duoc.historial_service.repository;

import dc.duoc.historial_service.model.TipoAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoAtencionRepository extends JpaRepository<TipoAtencion, Long> {
}