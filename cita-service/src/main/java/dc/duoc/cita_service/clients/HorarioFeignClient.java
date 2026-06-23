package dc.duoc.cita_service.clients;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "horario-service", path = "/api/v1/horarios")
public interface HorarioFeignClient {
    @GetMapping("/{id}")
    ResponseEntity<Map<String, Object>> obtenerHorarioPorId(@PathVariable("id") Long id);
}
