package dc.duoc.historial_service.exception;

public class HistorialNotFoundException extends RuntimeException {
    public HistorialNotFoundException(String mensaje) {
        super(mensaje);
    }
}