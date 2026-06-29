package dc.duoc.receta_service.mapper;

import dc.duoc.receta_service.DTO.RecetaDTO;
import dc.duoc.receta_service.model.Receta;
import org.springframework.stereotype.Component;

@Component
public class RecetaMapper {

    public RecetaDTO toDTO(Receta receta) {
        if (receta == null) return null;
        RecetaDTO dto = new RecetaDTO();
        dto.setId(receta.getId());
        dto.setPacienteId(receta.getPacienteId());
        dto.setDoctorId(receta.getDoctorId());
        dto.setMedicamento(receta.getMedicamento());
        dto.setDosificacion(receta.getDosificacion());
        dto.setFecha(receta.getFecha());
        dto.setTipoRecetaId(receta.getTipoRecetaId());
        return dto;
    }

    public Receta toEntity(RecetaDTO dto) {
        if (dto == null) return null;
        Receta entity = new Receta();
        entity.setId(dto.getId());
        entity.setPacienteId(dto.getPacienteId());
        entity.setDoctorId(dto.getDoctorId());
        entity.setMedicamento(dto.getMedicamento());
        entity.setDosificacion(dto.getDosificacion());
        entity.setFecha(dto.getFecha());
        entity.setTipoRecetaId(dto.getTipoRecetaId());
        return entity;
    }
}