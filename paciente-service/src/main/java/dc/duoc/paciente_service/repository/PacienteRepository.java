package dc.duoc.paciente_service.repository;

import dc.duoc.paciente_service.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByRutIgnoreCase(String rut);

    List<Paciente> findByPacienteGeneroId(Long pacienteGeneroId);

    List<Paciente> findByApellidosContainingIgnoreCase(String apellidoClave);
}