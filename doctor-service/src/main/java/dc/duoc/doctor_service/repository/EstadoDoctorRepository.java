package dc.duoc.doctor_service.repository;

import dc.duoc.doctor_service.model.EstadoDoctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoDoctorRepository extends JpaRepository<EstadoDoctor, Long> {
}