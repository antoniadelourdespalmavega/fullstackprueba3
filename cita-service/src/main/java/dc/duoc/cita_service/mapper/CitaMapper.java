package dc.duoc.cita_service.mapper;

import dc.duoc.cita_service.DTO.CitaDTO; // 🆕 Cambiamos la importación al nuevo CitaDTO
import dc.duoc.cita_service.model.Cita;
import org.springframework.stereotype.Component;

@Component
public class CitaMapper {


    public Cita toEntity(CitaDTO dto) {
        if (dto == null) return null;

        Cita cita = new Cita();

        // 🔄 VALIDACIÓN CLAVE: Solo asignamos el ID si viene explícitamente en el DTO (para actualizaciones PUT).

        if (dto.getId() != null && dto.getId() != 0) {
            cita.setId(dto.getId());
        }

        cita.setPacienteId(dto.getPacienteId());
        cita.setDoctorId(dto.getDoctorId());
        cita.setHorarioId(dto.getHorarioId());
        cita.setEstadoId(dto.getEstadoId());   // Mapeo del ID de Estado
        cita.setFecha(dto.getFecha());
        cita.setMotivo(dto.getMotivo());

        return cita;
    }
}