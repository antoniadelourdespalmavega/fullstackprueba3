package dc.duoc.paciente_service.mapper;

import dc.duoc.paciente_service.DTO.PacienteDTO;
import dc.duoc.paciente_service.model.Paciente;
import org.springframework.stereotype.Component;

@Component
public class PacienteMapper {

    public PacienteDTO toDTO(Paciente paciente) {
        if (paciente == null) return null;
        PacienteDTO dto = new PacienteDTO();
        dto.setId(paciente.getId());
        dto.setRut(paciente.getRut());
        dto.setNombres(paciente.getNombres());
        dto.setApellidos(paciente.getApellidos());
        dto.setPacienteGeneroId(paciente.getPacienteGeneroId());
        dto.setEdad(paciente.getEdad());
        dto.setTelefono(paciente.getTelefono());
        return dto;
    }

    public Paciente toEntity(PacienteDTO dto) {
        if (dto == null) return null;
        Paciente entity = new Paciente();
        entity.setId(dto.getId());
        entity.setRut(dto.getRut());
        entity.setNombres(dto.getNombres());
        entity.setApellidos(dto.getApellidos());
        entity.setPacienteGeneroId(dto.getPacienteGeneroId());
        entity.setEdad(dto.getEdad());
        entity.setTelefono(dto.getTelefono());
        return entity;
    }
}