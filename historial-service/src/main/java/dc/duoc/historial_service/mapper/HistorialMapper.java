package dc.duoc.historial_service.mapper;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.model.Historial;
import org.springframework.stereotype.Component;

@Component
public class HistorialMapper {

    public HistorialDTO toDTO(Historial historial) {
        if (historial == null) return null;
        HistorialDTO dto = new HistorialDTO();
        dto.setId(historial.getId());
        dto.setPacienteId(historial.getPacienteId());
        dto.setFecha(historial.getFecha());
        dto.setDiagnostico(historial.getDiagnostico());
        dto.setTratamiento(historial.getTratamiento());
        dto.setTipoAtencionId(historial.getTipoAtencionId());
        return dto;
    }

    public Historial toEntity(HistorialDTO dto) {
        if (dto == null) return null;
        Historial entity = new Historial();
        entity.setId(dto.getId());
        entity.setPacienteId(dto.getPacienteId());
        entity.setFecha(dto.getFecha());
        entity.setDiagnostico(dto.getDiagnostico());
        entity.setTratamiento(dto.getTratamiento());
        entity.setTipoAtencionId(dto.getTipoAtencionId());
        return entity;
    }
}