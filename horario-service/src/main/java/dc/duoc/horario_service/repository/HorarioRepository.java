package dc.duoc.horario_service.repository;

import dc.duoc.horario_service.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByDoctorId(Long doctorId);

    List<Horario> findByDiaSemanaIgnoreCase(String diaSemana);

    List<Horario> findByEstadoHorarioId(Long estadoHorarioId);
}