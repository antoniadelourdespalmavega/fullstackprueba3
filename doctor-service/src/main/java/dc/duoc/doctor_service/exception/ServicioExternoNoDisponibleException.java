package dc.duoc.doctor_service.exception;

public class ServicioExternoNoDisponibleException extends RuntimeException {
    public ServicioExternoNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}