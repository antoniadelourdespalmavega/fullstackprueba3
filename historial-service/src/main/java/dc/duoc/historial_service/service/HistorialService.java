package dc.duoc.historial_service.service;

import dc.duoc.historial_service.DTO.HistorialDTO;
import dc.duoc.historial_service.DTO.HistorialDetalleDTO;
import dc.duoc.historial_service.clients.PacienteFeignClient;
import dc.duoc.historial_service.exception.HistorialNotFoundException;
import dc.duoc.historial_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.historial_service.mapper.HistorialMapper;
import dc.duoc.historial_service.model.Historial;
import dc.duoc.historial_service.repository.HistorialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HistorialService {

    @Autowired
    private HistorialRepository historialRepository;

    @Autowired
    private PacienteFeignClient pacienteFeignClient;

    @Autowired
    private TipoAtencionService tipoAtencionService;

    @Autowired
    private HistorialMapper historialMapper;

    public HistorialDetalleDTO obtenerHistorialDetalladoSeguro(Long id) {
        Historial historial = historialRepository.findById(id)
                .orElseThrow(() -> new HistorialNotFoundException("El registro de historial clínico con el ID " + id + " no existe."));

        HistorialDetalleDTO detalle = new HistorialDetalleDTO();
        detalle.setId(historial.getId());
        detalle.setPacienteId(historial.getPacienteId());
        detalle.setFecha(historial.getFecha());
        detalle.setDiagnostico(historial.getDiagnostico());
        detalle.setTratamiento(historial.getTratamiento());

        String nombreTipo = tipoAtencionService.obtenerNombreTipo(historial.getTipoAtencionId());
        detalle.setTipoAtencion(nombreTipo);

        try {
            Map<String, Object> paciente = pacienteFeignClient.obtenerPacientePorId(historial.getPacienteId()).getBody();
            if (paciente != null) {
                String nombreCompleto = paciente.get("nombres") + " " + paciente.get("apellidos");
                detalle.setNombrePaciente(nombreCompleto);
            }
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El microservicio de Pacientes no responde. Comunicación OpenFeign fallida.");
        }

        return detalle;
    }

    public List<HistorialDetalleDTO> listarDetallados() {
        return historialRepository.findAll().stream()
                .map(historial -> obtenerHistorialDetalladoSeguro(historial.getId()))
                .collect(Collectors.toList());
    }

    public HistorialDTO guardarSeguro(HistorialDTO dto) {
        if (dto.getFecha() == null) {
            dto.setFecha(LocalDate.now());
        }
        Historial entidad = historialMapper.toEntity(dto);
        Historial guardado = historialRepository.save(entidad);
        return historialMapper.toDTO(guardado);
    }

    public HistorialDTO actualizarSeguro(Long id, HistorialDTO dto) {
        historialRepository.findById(id)
                .orElseThrow(() -> new HistorialNotFoundException("Imposible actualizar. El historial ID " + id + " no existe."));
        dto.setId(id);
        if (dto.getFecha() == null) {
            dto.setFecha(LocalDate.now());
        }
        Historial entidad = historialMapper.toEntity(dto);
        Historial actualizado = historialRepository.save(entidad);
        return historialMapper.toDTO(actualizado);
    }

    public void eliminarSeguro(Long id) {
        historialRepository.findById(id)
                .orElseThrow(() -> new HistorialNotFoundException("Imposible eliminar. El historial ID " + id + " no existe."));
        historialRepository.deleteById(id);
    }

    // OPTIMIZADO: Consulta directa al repositorio por Paciente ID
    public List<HistorialDetalleDTO> buscarPorPacienteId(Long pacienteId) {
        return historialRepository.findByPacienteId(pacienteId).stream()
                .map(h -> obtenerHistorialDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }

    // OPTIMIZADO: Consulta indexada directa por diagnóstico parcial
    public List<HistorialDetalleDTO> buscarPorDiagnostico(String palabraClave) {
        return historialRepository.findByDiagnosticoContainingIgnoreCase(palabraClave).stream()
                .map(h -> obtenerHistorialDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }

    public List<HistorialDetalleDTO> buscarPorTratamientoCritico(String tratamiento) {
        // 🔄 CORREGIDO: Se cambia 'treatment' por 'tratamiento'
        return historialRepository.findByTratamientoContainingIgnoreCase(tratamiento).stream()
                .map(h -> obtenerHistorialDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }

    // 🆕 NUEVO: Consulta directa al repositorio filtrada por Tipo de Atención ID
    public List<HistorialDetalleDTO> buscarPorTipoAtencionId(Long tipoAtencionId) {
        return historialRepository.findByTipoAtencionId(tipoAtencionId).stream()
                .map(h -> obtenerHistorialDetalladoSeguro(h.getId()))
                .collect(Collectors.toList());
    }
}