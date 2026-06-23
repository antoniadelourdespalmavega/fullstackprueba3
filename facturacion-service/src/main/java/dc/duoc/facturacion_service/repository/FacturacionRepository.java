package dc.duoc.facturacion_service.repository;

import dc.duoc.facturacion_service.model.Facturacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacturacionRepository extends JpaRepository<Facturacion, Long> {

    List<Facturacion> findByEstadoPagoId(Long estadoPagoId);

    // 🔄 Modificado: 'limite' cambiado por 'minimo' por requerimiento
    List<Facturacion> findByMontoGreaterThan(Double minimo);

    Optional<Facturacion> findByCitaId(Long citaId);

    // 🆕 CONSULTA PERSONALIZADA: Filtrar facturas por una fecha específica
    List<Facturacion> findByFechaEmision(LocalDate fecha);
}