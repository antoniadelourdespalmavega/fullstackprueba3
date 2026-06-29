package dc.duoc.facturacion_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "cita-service")
public interface CitaFeignClient {

    // 🔄 REQUERIDO: Se añade ("id") dentro de la anotación para cumplir el estándar de compilación de Spring Boot
    @GetMapping("/api/v1/citas/{id}")
    ResponseEntity<Map<String, Object>> obtenerCitaPorId(@PathVariable("id") Long id);
}