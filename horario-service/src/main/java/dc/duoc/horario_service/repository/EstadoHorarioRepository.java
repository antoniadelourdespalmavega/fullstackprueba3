package dc.duoc.horario_service.repository;

import dc.duoc.horario_service.model.EstadoHorario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoHorarioRepository extends JpaRepository<EstadoHorario, Long> {
}