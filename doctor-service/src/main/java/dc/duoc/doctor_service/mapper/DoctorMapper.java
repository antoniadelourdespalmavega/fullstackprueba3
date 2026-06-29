package dc.duoc.doctor_service.mapper;

import dc.duoc.doctor_service.DTO.DoctorDTO;
import dc.duoc.doctor_service.DTO.DoctorDetalleDTO;
import dc.duoc.doctor_service.model.Doctor;
import org.springframework.stereotype.Component;

@Component
public class DoctorMapper {

    public DoctorDTO toDTO(Doctor doctor) {
        if (doctor == null) return null;
        DoctorDTO dto = new DoctorDTO();
        dto.setId(doctor.getId());
        dto.setNombres(doctor.getNombres());
        dto.setApellidos(doctor.getApellidos());
        dto.setEspecialidadId(doctor.getEspecialidadId());
        dto.setTelefono(doctor.getTelefono());
        dto.setCorreo(doctor.getCorreo());
        dto.setNumeroColegiado(doctor.getNumeroColegiado());
        dto.setEstadoDoctorId(doctor.getEstadoDoctorId());
        return dto;
    }

    public Doctor toEntity(DoctorDTO dto) {
        if (dto == null) return null;
        Doctor doctor = new Doctor();

        // 🔄 CORRECCIÓN CLAVE: Solo asignamos el ID si el DTO explícitamente trae uno válido (para actualizaciones PUT)
        // Si viene null o es 0 (como en un POST), no lo seteamos para permitir el AUTO_INCREMENT de la base de datos
        if (dto.getId() != null && dto.getId() != 0) {
            doctor.setId(dto.getId());
        }

        doctor.setNombres(dto.getNombres());
        doctor.setApellidos(dto.getApellidos());
        doctor.setEspecialidadId(dto.getEspecialidadId());
        doctor.setTelefono(dto.getTelefono());
        doctor.setCorreo(dto.getCorreo());
        doctor.setNumeroColegiado(dto.getNumeroColegiado());
        doctor.setEstadoDoctorId(dto.getEstadoDoctorId());
        return doctor;
    }

    public DoctorDetalleDTO toDetalleDTO(Doctor doctor) {
        if (doctor == null) return null;
        DoctorDetalleDTO dto = new DoctorDetalleDTO();
        dto.setId(doctor.getId());
        dto.setNombres(doctor.getNombres());
        dto.setApellidos(doctor.getApellidos());
        dto.setTelefono(doctor.getTelefono());
        dto.setCorreo(doctor.getCorreo());
        dto.setNumeroColegiado(doctor.getNumeroColegiado());
        return dto;
    }
}