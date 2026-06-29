package dc.duoc.cita_service.repository;

import dc.duoc.cita_service.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    // 1. Mover "buscar por estado" a Query de Base de datos usando el ID del nano-servicio
    List<Cita> findByEstadoId(Long estadoId);

    // 2. Mover "buscar citas de hoy" directamente al repositorio
    List<Cita> findByFecha(LocalDate fecha); // [cite: 53]

    // 3. Mover "buscar por paciente" a consulta directa
    List<Cita> findByPacienteId(Long pacienteId); // [cite: 54]

    // 4. Mover "próximas citas del doctor" a consulta indexada en la BD
    List<Cita> findByDoctorIdAndFechaGreaterThanEqual(Long doctorId, LocalDate fecha); // [cite: 54]

    // 5. CONSULTA PERSONALIZADA: Buscar citas en un rango de fechas dado
    List<Cita> findByFechaBetween(LocalDate fechaInicio, LocalDate fechaFin);

}