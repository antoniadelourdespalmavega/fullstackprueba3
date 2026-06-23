package dc.duoc.especialidad_service.mapper;

import dc.duoc.especialidad_service.DTO.EspecialidadDTO;
import dc.duoc.especialidad_service.model.Especialidad;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EspecialidadMapper {

    public EspecialidadDTO toDTO(Especialidad especialidad) {
        if (especialidad == null) return null;
        EspecialidadDTO dto = new EspecialidadDTO();
        dto.setId(especialidad.getId());
        dto.setNombre(especialidad.getNombre());
        dto.setDescripcion(especialidad.getDescripcion());
        dto.setCategoriaId(especialidad.getCategoriaId());
        return dto;
    }

    public Especialidad toEntity(EspecialidadDTO dto) {
        if (dto == null) return null;
        Especialidad entity = new Especialidad();

        // 🔄 PROTECCIÓN CLAVE: Evita setear un ID nulo/cero para salvaguardar el AUTO_INCREMENT de la BD
        if (dto.getId() != null && dto.getId() != 0) {
            entity.setId(dto.getId());
        }

        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setCategoriaId(dto.getCategoriaId());
        return entity;
    }

    public List<EspecialidadDTO> toListDTO(List<Especialidad> especialidades) {
        if (especialidades == null) return null;
        return especialidades.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}