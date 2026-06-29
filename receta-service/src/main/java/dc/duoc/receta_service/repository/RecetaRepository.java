package dc.duoc.receta_service.repository;

import dc.duoc.receta_service.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    List<Receta> findByPacienteId(Long pacienteId);

    List<Receta> findByDoctorId(Long doctorId);

    List<Receta> findByMedicamentoContainingIgnoreCase(String nombreFarmaco);

    @Query("SELECT r FROM Receta r WHERE YEAR(r.fecha) = :anio")
    List<Receta> findRecetasPorAnio(@Param("anio") int anio);
}