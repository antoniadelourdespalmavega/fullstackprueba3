package dc.duoc.receta_service.service;

import dc.duoc.receta_service.DTO.RecetaDTO;
import dc.duoc.receta_service.DTO.RecetaDetalleDTO;
import dc.duoc.receta_service.clients.DoctorFeignClient;
import dc.duoc.receta_service.clients.PacienteFeignClient;
import dc.duoc.receta_service.exception.RecetaNotFoundException;
import dc.duoc.receta_service.exception.ServicioExternoNoDisponibleException;
import dc.duoc.receta_service.mapper.RecetaMapper;
import dc.duoc.receta_service.model.Receta;
import dc.duoc.receta_service.repository.RecetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RecetaService {

    @Autowired
    private RecetaRepository recetaRepository;

    @Autowired
    private PacienteFeignClient pacienteFeignClient;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private TipoRecetaService tipoRecetaService; // <- Nano-servicio inyectado

    @Autowired
    private RecetaMapper recetaMapper;

    public RecetaDetalleDTO obtenerRecetaDetalladaSeguro(Long id) {
        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new RecetaNotFoundException("La receta con el ID " + id + " no existe."));

        RecetaDetalleDTO detalle = new RecetaDetalleDTO();
        detalle.setId(receta.getId());
        detalle.setPacienteId(receta.getPacienteId());
        detalle.setDoctorId(receta.getDoctorId());
        detalle.setMedicamento(receta.getMedicamento());
        detalle.setDosificacion(receta.getDosificacion());
        detalle.setFecha(receta.getFecha());

        // 1. Traducir el ID numérico al texto correspondiente usando el nano-servicio
        String nombreTipo = tipoRecetaService.obtenerNombreTipo(receta.getTipoRecetaId());
        detalle.setTipoReceta(nombreTipo);

        // 2. Resolver datos del Paciente mediante OpenFeign
        try {
            Map<String, Object> paciente = pacienteFeignClient.obtenerPacientePorId(receta.getPacienteId()).getBody();
            if (paciente != null) {
                detalle.setNombrePaciente(paciente.get("nombres") + " " + paciente.get("apellidos"));
            }
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El microservicio de Pacientes no responde. Comunicación OpenFeign fallida.");
        }

        // 3. Resolver datos del Doctor mediante OpenFeign
        try {
            Map<String, Object> doctor = doctorFeignClient.obtenerDoctorPorId(receta.getDoctorId()).getBody();
            if (doctor != null) {
                detalle.setNombreDoctor("Dr/Dra. " + doctor.get("nombres") + " " + doctor.get("apellidos"));
            }
        } catch (Exception e) {
            throw new ServicioExternoNoDisponibleException("El microservicio de Doctores no responde. Comunicación OpenFeign fallida.");
        }

        return detalle;
    }

    public List<RecetaDetalleDTO> listarDetalladasSeguro() {
        return recetaRepository.findAll().stream()
                .map(receta -> obtenerRecetaDetalladaSeguro(receta.getId()))
                .collect(Collectors.toList());
    }

    public RecetaDTO guardarSeguro(RecetaDTO dto) {
        if (dto.getFecha() == null) {
            dto.setFecha(LocalDate.now());
        }
        Receta receta = recetaMapper.toEntity(dto);
        Receta guardada = recetaRepository.save(receta);
        return recetaMapper.toDTO(guardada);
    }

    public RecetaDTO actualizarSeguro(Long id, RecetaDTO dto) {
        recetaRepository.findById(id)
                .orElseThrow(() -> new RecetaNotFoundException("No se puede actualizar. La receta ID " + id + " no existe."));

        dto.setId(id);
        if (dto.getFecha() == null) {
            dto.setFecha(LocalDate.now());
        }
        Receta receta = recetaMapper.toEntity(dto);
        Receta actualizada = recetaRepository.save(receta);
        return recetaMapper.toDTO(actualizada);
    }

    public void eliminarSeguro(Long id) {
        recetaRepository.findById(id)
                .orElseThrow(() -> new RecetaNotFoundException("No se puede eliminar. La receta ID " + id + " no existe."));
        recetaRepository.deleteById(id);
    }

    // OPTIMIZADO: Consulta directa indexada por paciente ID
    public List<RecetaDetalleDTO> listarPorPaciente(Long pacienteId) {
        return recetaRepository.findByPacienteId(pacienteId).stream()
                .map(r -> obtenerRecetaDetalladaSeguro(r.getId()))
                .collect(Collectors.toList());
    }

    // OPTIMIZADO: Consulta directa indexada por doctor ID
    public List<RecetaDetalleDTO> listarPorDoctor(Long doctorId) {
        return recetaRepository.findByDoctorId(doctorId).stream()
                .map(r -> obtenerRecetaDetalladaSeguro(r.getId()))
                .collect(Collectors.toList());
    }

    // OPTIMIZADO: Consulta indexada directa por similitud de caracteres (LIKE SQL)
    public List<RecetaDetalleDTO> buscarPorMedicamento(String nombreFarmaco) {
        return recetaRepository.findByMedicamentoContainingIgnoreCase(nombreFarmaco).stream()
                .map(r -> obtenerRecetaDetalladaSeguro(r.getId()))
                .collect(Collectors.toList());
    }

    // OPTIMIZADO: Consulta directa por año delegada a Base de Datos
    public List<RecetaDetalleDTO> listarRecetasAnuales() {
        int anioActual = LocalDate.now().getYear();
        return recetaRepository.findRecetasPorAnio(anioActual).stream()
                .map(r -> obtenerRecetaDetalladaSeguro(r.getId()))
                .collect(Collectors.toList());
    }
}