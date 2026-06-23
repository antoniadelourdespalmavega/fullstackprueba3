package dc.duoc.especialidad_service.service;

import dc.duoc.especialidad_service.DTO.EspecialidadDetalleDTO;
import dc.duoc.especialidad_service.exception.EspecialidadDuplicadaException;
import dc.duoc.especialidad_service.exception.EspecialidadNotFoundException;
import dc.duoc.especialidad_service.model.Especialidad;
import dc.duoc.especialidad_service.repository.EspecialidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EspecialidadService {

    @Autowired
    private EspecialidadRepository especialidadRepository;

    @Autowired
    private CategoriaEspecialidadService categoriaEspecialidadService;

    public EspecialidadDetalleDTO mapearADetalleDTO(Especialidad esp) {
        EspecialidadDetalleDTO dto = new EspecialidadDetalleDTO();
        dto.setId(esp.getId());
        dto.setNombre(esp.getNombre());
        dto.setDescripcion(esp.getDescripcion());

        String nombreCat = categoriaEspecialidadService.obtenerNombreCategoria(esp.getCategoriaId());
        dto.setNombreCategoria(nombreCat);

        return dto;
    }

    public Especialidad buscarPorIdSeguro(Long id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new EspecialidadNotFoundException("La especialidad con el ID " + id + " no existe."));
    }

    public EspecialidadDetalleDTO obtenerDetallePorId(Long id) {
        return mapearADetalleDTO(buscarPorIdSeguro(id));
    }

    public List<EspecialidadDetalleDTO> listarTodasDetalladas() {
        return especialidadRepository.findAll().stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());
    }

    public Especialidad guardarSeguro(Especialidad especialidad) {
        especialidadRepository.findByNombreIgnoreCase(especialidad.getNombre())
                .ifPresent(e -> {
                    throw new EspecialidadDuplicadaException("Ya existe una especialidad con el nombre: " + especialidad.getNombre());
                });
        return especialidadRepository.save(especialidad);
    }

    public void eliminar(Long id) {
        especialidadRepository.deleteById(id);
    }

    public Especialidad actualizar(Especialidad especialidad) {
        return especialidadRepository.save(especialidad);
    }

    // 🆕 METODOS CORREGIDOS CON LANZAMIENTO DEL ERROR 404

    public List<EspecialidadDetalleDTO> listarPorCategoria(Long categoriaId) {
        List<EspecialidadDetalleDTO> lista = especialidadRepository.findByCategoriaId(categoriaId).stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());

        // 🔄 Si la lista está vacía, obligamos a lanzar la excepción para gatillar el 404
        if (lista.isEmpty()) {
            throw new EspecialidadNotFoundException("No se encontraron especialidades registradas para la categoría con ID: " + categoriaId);
        }

        return lista;
    }

    public List<EspecialidadDetalleDTO> listarPorLetraInicial(String letra) {
        List<EspecialidadDetalleDTO> lista = especialidadRepository.findByNombreStartingWithIgnoreCase(letra).stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());

        // 🔄 Si la lista está vacía, obligamos a lanzar la excepción para gatillar el 404
        if (lista.isEmpty()) {
            throw new EspecialidadNotFoundException("No se encontraron especialidades que comiencen con la letra: '" + letra + "'");
        }

        return lista;
    }

    public List<EspecialidadDetalleDTO> listarOrdenadasAlfabeticamente() {
        List<EspecialidadDetalleDTO> lista = especialidadRepository.findAllByOrderByNombreAsc().stream()
                .map(this::mapearADetalleDTO)
                .collect(Collectors.toList());

        // 🔄 Si el catálogo global está completamente vacío, también mandamos un 404 descriptivo
        if (lista.isEmpty()) {
            throw new EspecialidadNotFoundException("El catálogo de especialidades médicas se encuentra vacío.");
        }

        return lista;
    }
}