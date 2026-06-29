package dc.duoc.especialidad_service.exception;

public class EspecialidadNotFoundException extends RuntimeException {
    public EspecialidadNotFoundException(String mensaje) {
        super(mensaje);
    }
}