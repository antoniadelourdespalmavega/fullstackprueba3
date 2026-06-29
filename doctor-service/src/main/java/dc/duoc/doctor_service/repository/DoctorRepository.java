package dc.duoc.doctor_service.repository;

import dc.duoc.doctor_service.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findByEspecialidadId(Long especialidadId);

    Optional<Doctor> findByNumeroColegiadoIgnoreCase(String numeroColegiado);

    List<Doctor> findByApellidosContainingIgnoreCase(String apellido);

    List<Doctor> findByEstadoDoctorId(Long estadoDoctorId);

}