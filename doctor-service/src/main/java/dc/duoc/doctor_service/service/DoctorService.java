package dc.duoc.doctor_service.service;

import dc.duoc.doctor_service.DTO.DoctorDetalleDTO;
import dc.duoc.doctor_service.clients.EspecialidadFeignClient;
import dc.duoc.doctor_service.exception.DoctorNotFoundException;
import dc.duoc.doctor_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.doctor_service.mapper.DoctorMapper;
import dc.duoc.doctor_service.model.Doctor;
import dc.duoc.doctor_service.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private EspecialidadFeignClient especialidadFeignClient;

    @Autowired
    private EstadoDoctorService estadoDoctorService;

    @Autowired
    private DoctorMapper doctorMapper;

    public DoctorDetalleDTO obtenerDoctorDetallado(Long idDoctor) {
        Doctor doctor = doctorRepository.findById(idDoctor)
                .orElseThrow(() -> new DoctorNotFoundException("El doctor con el ID " + idDoctor + " no está registrado en el sistema."));

        DoctorDetalleDTO detalle = doctorMapper.toDetalleDTO(doctor);
        String nombreEstado = estadoDoctorService.obtenerNombreEstado(doctor.getEstadoDoctorId());
        detalle.setEstadoDoctor(nombreEstado);

        try {
            Map<String, Object> especialidad = especialidadFeignClient.obtenerEspecialidadPorId(doctor.getEspecialidadId()).getBody();
            if (especialidad != null) {
                detalle.setNombreEspecialidad((String) especialidad.get("nombre"));
            } else {
                detalle.setNombreEspecialidad("Sin Especialidad Asignada (ID erróneo)");
            }
        } catch (feign.FeignException.NotFound e) {
            // Tolera registros con IDs corruptos o desactualizados (como el ID 0) sin tirar la petición global
            detalle.setNombreEspecialidad("Sin Especialidad Asignada (ID erróneo)");
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El servicio de Especialidades no responde. La comunicación Feign ha fallado.");
        }

        return detalle;
    }

    public List<DoctorDetalleDTO> listarDetallados() {
        return doctorRepository.findAll().stream()
                .map(doctor -> obtenerDoctorDetallado(doctor.getId()))
                .collect(Collectors.toList());
    }

    public List<DoctorDetalleDTO> listarPorEspecialidad(Long especialidadId) {
        List<Doctor> doctores = doctorRepository.findByEspecialidadId(especialidadId);
        if (doctores.isEmpty()) {
            throw new DoctorNotFoundException("No se encontraron doctores registrados para la especialidad ID: " + especialidadId);
        }
        return doctores.stream()
                .map(d -> obtenerDoctorDetallado(d.getId()))
                .collect(Collectors.toList());
    }

    public DoctorDetalleDTO buscarPorNumeroColegiado(String numeroColegiado) {
        Doctor doctor = doctorRepository.findByNumeroColegiadoIgnoreCase(numeroColegiado)
                .orElseThrow(() -> new DoctorNotFoundException("No se encontró ningún doctor con el número de colegiado: " + numeroColegiado));
        return obtenerDoctorDetallado(doctor.getId());
    }

    public List<DoctorDetalleDTO> buscarPorApellido(String apellido) {
        List<Doctor> doctores = doctorRepository.findByApellidosContainingIgnoreCase(apellido);
        if (doctores.isEmpty()) {
            throw new DoctorNotFoundException("No se encontraron doctores con el apellido coincidente: " + apellido);
        }
        return doctores.stream()
                .map(d -> obtenerDoctorDetallado(d.getId()))
                .collect(Collectors.toList());
    }

    public Doctor guardar(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public Doctor actualizar(Doctor doctor) {
        if (!doctorRepository.existsById(doctor.getId())) {
            throw new DoctorNotFoundException("No se puede actualizar. El doctor con ID " + doctor.getId() + " no existe.");
        }
        return doctorRepository.save(doctor);
    }

    public void eliminar(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new DoctorNotFoundException("No se puede eliminar. El doctor con ID " + id + " no existe.");
        }
        doctorRepository.deleteById(id);
    }

    public List<DoctorDetalleDTO> listarPorEstado(Long estadoId) {
        List<Doctor> doctores = doctorRepository.findByEstadoDoctorId(estadoId);
        if (doctores.isEmpty()) {
            throw new DoctorNotFoundException("No se encontraron doctores con el estado ID: " + estadoId);
        }
        return doctores.stream()
                .map(d -> obtenerDoctorDetallado(d.getId()))
                .collect(Collectors.toList());
    }
}