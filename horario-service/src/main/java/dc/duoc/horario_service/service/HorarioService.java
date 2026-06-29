package dc.duoc.horario_service.service;

import dc.duoc.horario_service.DTO.HorarioDTO;
import dc.duoc.horario_service.DTO.HorarioDetalleDTO;
import dc.duoc.horario_service.clients.DoctorFeignClient;
import dc.duoc.horario_service.exception.HorarioNotFoundException;
import dc.duoc.horario_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.horario_service.mapper.HorarioMapper;
import dc.duoc.horario_service.model.Horario;
import dc.duoc.horario_service.repository.HorarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HorarioService {

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private EstadoHorarioService estadoHorarioService; // <- Nano-servicio inyectado

    @Autowired
    private HorarioMapper horarioMapper;

    public HorarioDetalleDTO obtenerHorarioDetalladoSeguro(Long id) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new HorarioNotFoundException("El horario con el ID " + id + " no existe."));

        HorarioDetalleDTO detalle = new HorarioDetalleDTO();
        detalle.setId(horario.getId());
        detalle.setDoctorId(horario.getDoctorId());
        detalle.setDiaSemana(horario.getDiaSemana());
        detalle.setHoraInicio(horario.getHoraInicio());
        detalle.setHoraFin(horario.getHoraFin());

        // 1. Traducir el ID de disponibilidad en un texto explícito
        String textoDisponibilidad = estadoHorarioService.obtenerNombreEstado(horario.getEstadoHorarioId());
        detalle.setDisponibilidad(textoDisponibilidad);

        // 2. Resolver externamente los datos de Doctor vía OpenFeign
        try {
            Map<String, Object> doctor = doctorFeignClient.obtenerDoctorPorId(horario.getDoctorId()).getBody();
            if (doctor != null) {
                String nombreCompleto = "Dr/Dra. " + doctor.get("nombres") + " " + doctor.get("apellidos");
                detalle.setNombreDoctor(nombreCompleto);
            }
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El microservicio de Doctores no responde. Comunicación OpenFeign fallida.");
        }

        return detalle;
    }

    public List<HorarioDetalleDTO> listarSeguro() {
        return horarioRepository.findAll().stream()
                .map(horario -> obtenerHorarioDetalladoSeguro(horario.getId()))
                .collect(Collectors.toList());
    }

    public HorarioDTO guardarSeguro(HorarioDTO dto) {
        Horario horario = horarioMapper.toEntity(dto);
        Horario guardado = horarioRepository.save(horario);
        return horarioMapper.toDTO(guardado);
    }

    public HorarioDTO actualizarSeguro(Long id, HorarioDTO dto) {
        horarioRepository.findById(id)
                .orElseThrow(() -> new HorarioNotFoundException("No se puede actualizar. El horario ID " + id + " no existe."));

        dto.setId(id);
        Horario horario = horarioMapper.toEntity(dto);
        Horario actualizado = horarioRepository.save(horario);
        return horarioMapper.toDTO(actualizado);
    }

    public void eliminarSeguro(Long id) {
        horarioRepository.findById(id)
                .orElseThrow(() -> new HorarioNotFoundException("No se puede eliminar. El horario ID " + id + " no existe."));
        horarioRepository.deleteById(id);
    }


    public List<HorarioDetalleDTO> buscarPorDoctor(Long doctorId) {
        return horarioRepository.findByDoctorId(doctorId).stream()
                .map(h -> obtenerHorarioDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }


    public List<HorarioDetalleDTO> buscarPorDia(String dia) {
        return horarioRepository.findByDiaSemanaIgnoreCase(dia).stream()
                .map(h -> obtenerHorarioDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }


    public List<HorarioDetalleDTO> listarDisponibles() {
        return horarioRepository.findByEstadoHorarioId(1L).stream()
                .map(h -> obtenerHorarioDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }
}