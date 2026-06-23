package dc.duoc.cita_service.service;

import dc.duoc.cita_service.DTO.CitaDetalleDTO;
import dc.duoc.cita_service.clients.DoctorFeignClient;
import dc.duoc.cita_service.clients.PacienteFeignClient;
import dc.duoc.cita_service.clients.HorarioFeignClient;
import dc.duoc.cita_service.exception.CitaNotFoundException;
import dc.duoc.cita_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.cita_service.model.Cita;
import dc.duoc.cita_service.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private PacienteFeignClient pacienteFeignClient;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private HorarioFeignClient horarioFeignClient;

    @Autowired
    private EstadoCitaService estadoCitaService;

    public CitaDetalleDTO obtenerCitaDetallada(Long idCita) {
        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new CitaNotFoundException("La cita médica con el ID " + idCita + " no existe."));

        CitaDetalleDTO detalle = new CitaDetalleDTO();
        detalle.setIdCita(cita.getId());
        detalle.setFecha(cita.getFecha());
        detalle.setMotivo(cita.getMotivo());

        String nombreEstado = estadoCitaService.obtenerNombreEstado(cita.getEstadoId());
        detalle.setEstado(nombreEstado);

        try {
            Map<String, Object> paciente = pacienteFeignClient.obtenerPacientePorId(cita.getPacienteId()).getBody();
            if (paciente != null) {
                detalle.setNombrePaciente(paciente.get("nombres") + " " + paciente.get("apellidos"));
            }
        } catch (feign.FeignException.NotFound e) {
            throw new CitaNotFoundException("Error en cita: El Paciente con ID " + cita.getPacienteId() + " no está registrado.");
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El servicio de Pacientes no responde o está fuera de línea.");
        }

        try {
            Map<String, Object> doctor = doctorFeignClient.obtenerDoctorPorId(cita.getDoctorId()).getBody();
            if (doctor != null) {
                detalle.setNombreDoctor(doctor.get("nombres") + " " + doctor.get("apellidos"));
            }
        } catch (feign.FeignException.NotFound e) {
            throw new CitaNotFoundException("Error en cita: El Doctor con ID " + cita.getDoctorId() + " no está registrado.");
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El servicio de Doctores no responde o está fuera de línea.");
        }

        try {
            Map<String, Object> horario = horarioFeignClient.obtenerHorarioPorId(cita.getHorarioId()).getBody();
            if (horario != null) {
                String dia = (String) horario.get("diaSemana");
                String inicio = (String) horario.get("horaInicio");
                String fin = (String) horario.get("horaFin");
                detalle.setDetalleHorario(dia + " de " + inicio + " a " + fin);
            } else {
                detalle.setDetalleHorario("Horario sin datos");
            }
        } catch (feign.FeignException.NotFound e) {
            throw new CitaNotFoundException("Error en cita: El Horario con ID " + cita.getHorarioId() + " no existe.");
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El servicio de Horarios no responde o está fuera de línea.");
        }

        return detalle;
    }

    public List<CitaDetalleDTO> listarPorEstado(Long estadoId) {
        List<Cita> citas = citaRepository.findByEstadoId(estadoId);
        if (citas.isEmpty()) {
            throw new CitaNotFoundException("No se encontraron citas con el estado ID: " + estadoId);
        }
        return citas.stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }

    public List<CitaDetalleDTO> listarCitasDeHoy() {
        List<Cita> citas = citaRepository.findByFecha(LocalDate.now());
        if (citas.isEmpty()) {
            throw new CitaNotFoundException("No hay citas médicas calendarizadas para el día de hoy.");
        }
        return citas.stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }

    public List<CitaDetalleDTO> listarPorPaciente(Long pacienteId) {
        List<Cita> citas = citaRepository.findByPacienteId(pacienteId);
        if (citas.isEmpty()) {
            throw new CitaNotFoundException("No se encontró historial clínico ni citas para el paciente con ID: " + pacienteId);
        }
        return citas.stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }

    public List<CitaDetalleDTO> listarProximasDeDoctor(Long doctorId) {
        List<Cita> citas = citaRepository.findByDoctorIdAndFechaGreaterThanEqual(doctorId, LocalDate.now());
        if (citas.isEmpty()) {
            throw new CitaNotFoundException("El doctor con ID " + doctorId + " no tiene próximas citas agendadas.");
        }
        return citas.stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }

    public List<CitaDetalleDTO> listarDetalladas() {
        return citaRepository.findAll().stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }

    public Cita guardar(Cita cita) {
        return citaRepository.save(cita);
    }

    public void eliminar(Long id) {
        if (!citaRepository.existsById(id)) {
            throw new CitaNotFoundException("No se puede eliminar. Cita no encontrada con el ID: " + id);
        }
        citaRepository.deleteById(id);
    }

    public Cita actualizar(Cita cita) {
        if (!citaRepository.existsById(cita.getId())) {
            throw new CitaNotFoundException("No se puede actualizar. Cita no encontrada con el ID: " + cita.getId());
        }
        return citaRepository.save(cita);
    }

    public List<CitaDetalleDTO> listarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        List<Cita> citas = citaRepository.findByFechaBetween(inicio, fin);
        if (citas.isEmpty()) {
            throw new CitaNotFoundException("No se encontraron citas médicas en el rango de fechas proporcionado.");
        }
        return citas.stream()
                .map(cita -> obtenerCitaDetallada(cita.getId()))
                .collect(Collectors.toList());
    }
}