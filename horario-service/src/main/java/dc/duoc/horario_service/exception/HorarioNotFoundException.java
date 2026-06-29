package dc.duoc.horario_service.exception;

public class HorarioNotFoundException extends RuntimeException {
    public HorarioNotFoundException(String mensaje) {
        super(mensaje);
    }
}