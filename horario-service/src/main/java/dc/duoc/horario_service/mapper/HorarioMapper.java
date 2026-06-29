package dc.duoc.horario_service.mapper;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.model.Horario;
import org.springframework.stereotype.Component;

@Component
public class HorarioMapper {

    public HorarioDTO toDTO(Horario horario) {
        if (horario == null) return null;
        HorarioDTO dto = new HorarioDTO();
        dto.setId(horario.getId());
        dto.setDoctorId(horario.getDoctorId());
        dto.setDiaSemana(horario.getDiaSemana());
        dto.setHoraInicio(horario.getHoraInicio());
        dto.setHoraFin(horario.getHoraFin());
        dto.setEstadoHorarioId(horario.getEstadoHorarioId());
        return dto;
    }

    public Horario toEntity(HorarioDTO dto) {
        if (dto == null) return null;
        Horario entity = new Horario();
        entity.setId(dto.getId());
        entity.setDoctorId(dto.getDoctorId());
        entity.setDiaSemana(dto.getDiaSemana());
        entity.setHoraInicio(dto.getHoraInicio());
        entity.setHoraFin(dto.getHoraFin());
        entity.setEstadoHorarioId(dto.getEstadoHorarioId());
        return entity;
    }
}