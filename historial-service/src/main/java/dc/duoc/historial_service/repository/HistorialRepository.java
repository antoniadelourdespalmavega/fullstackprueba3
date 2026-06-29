package dc.duoc.historial_service.repository;

import dc.duoc.historial_service.model.Historial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HistorialRepository extends JpaRepository<Historial, Long> {

    List<Historial> findByPacienteId(Long pacienteId);

    List<Historial> findByDiagnosticoContainingIgnoreCase(String palabraClave);

    List<Historial> findByTratamientoContainingIgnoreCase(String tratamiento);

    //NUEVO: Consulta directa al repositorio por Tipo de Atención ID
    List<Historial> findByTipoAtencionId(Long tipoAtencionId);
}