package dc.duoc.paciente_service.repository;

import dc.duoc.paciente_service.model.PacienteGenero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PacienteGeneroRepository extends JpaRepository<PacienteGenero, Long> {
}