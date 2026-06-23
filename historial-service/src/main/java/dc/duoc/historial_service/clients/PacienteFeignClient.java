package dc.duoc.historial_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "paciente-service", path = "/api/v1/pacientes")
public interface PacienteFeignClient {

    @GetMapping("/{id}")
    ResponseEntity<Map<String, Object>> obtenerPacientePorId(@PathVariable("id") Long id);
}