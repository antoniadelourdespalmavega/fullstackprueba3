package dc.duoc.paciente_service.service;

import dc.duoc.paciente_service.DTO.PacienteDTO;
import dc.duoc.paciente_service.DTO.PacienteDetalleDTO;
import dc.duoc.paciente_service.exception.PacienteNotFoundException;
import dc.duoc.paciente_service.mapper.PacienteMapper;
import dc.duoc.paciente_service.model.Paciente;
import dc.duoc.paciente_service.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private PacienteGeneroService pacienteGeneroService; // <- Nano-servicio inyectado

    @Autowired
    private PacienteMapper pacienteMapper;

    public PacienteDetalleDTO transformarADetalleDTO(Paciente paciente) {
        PacienteDetalleDTO detalle = new PacienteDetalleDTO();
        detalle.setId(paciente.getId());
        detalle.setRut(paciente.getRut());
        detalle.setNombres(paciente.getNombres());
        detalle.setApellidos(paciente.getApellidos());
        detalle.setEdad(paciente.getEdad());
        detalle.setTelefono(paciente.getTelefono());

        // Traducir el ID numérico usando nuestro nano-servicio local
        String nombreGenero = pacienteGeneroService.obtenerNombreGenero(paciente.getPacienteGeneroId());
        detalle.setGenero(nombreGenero);

        return detalle;
    }

    public PacienteDetalleDTO buscarPorIdSeguro(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new PacienteNotFoundException("No es posible encontrar el paciente con ID " + id));
        return transformarADetalleDTO(paciente);
    }

    public List<PacienteDetalleDTO> listarSeguro() {
        return pacienteRepository.findAll().stream()
                .map(this::transformarADetalleDTO)
                .collect(Collectors.toList());
    }

    public PacienteDTO guardarSeguro(PacienteDTO dto) {
        Paciente paciente = pacienteMapper.toEntity(dto);
        Paciente guardado = pacienteRepository.save(paciente);
        return pacienteMapper.toDTO(guardado);
    }

    public PacienteDTO actualizarSeguro(Long id, PacienteDTO dto) {
        pacienteRepository.findById(id)
                .orElseThrow(() -> new PacienteNotFoundException("No es posible actualizar. El paciente con ID " + id + " no existe."));

        dto.setId(id);
        Paciente paciente = pacienteMapper.toEntity(dto);
        Paciente actualizado = pacienteRepository.save(paciente);
        return pacienteMapper.toDTO(actualizado);
    }

    public void eliminarSeguro(Long id) {
        pacienteRepository.findById(id)
                .orElseThrow(() -> new PacienteNotFoundException("No es posible eliminar. El paciente con ID " + id + " no existe."));
        pacienteRepository.deleteById(id);
    }

    // OPTIMIZADO: Consulta indexada directa por RUT a Base de Datos
    public PacienteDetalleDTO buscarPorRut(String rut) {
        Paciente paciente = pacienteRepository.findByRutIgnoreCase(rut)
                .orElseThrow(() -> new PacienteNotFoundException("No existe ningún paciente registrado con el RUT: " + rut));
        return transformarADetalleDTO(paciente);
    }

    // OPTIMIZADO: Consulta indexada directa filtrada por ID de Género
    public List<PacienteDetalleDTO> listarPorGenero(Long generoId) {
        return pacienteRepository.findByPacienteGeneroId(generoId).stream()
                .map(this::transformarADetalleDTO)
                .collect(Collectors.toList());
    }

    // OPTIMIZADO: Consulta de coincidencia parcial delegada a la Base de Datos
    public List<PacienteDetalleDTO> buscarPorApellido(String apellidoClave) {
        return pacienteRepository.findByApellidosContainingIgnoreCase(apellidoClave).stream()
                .map(this::transformarADetalleDTO)
                .collect(Collectors.toList());
    }
}