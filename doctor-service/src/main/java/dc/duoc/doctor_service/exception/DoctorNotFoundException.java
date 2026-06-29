package dc.duoc.doctor_service.exception;

public class DoctorNotFoundException extends RuntimeException {
    public DoctorNotFoundException(String mensaje) {
        super(mensaje);
    }
}