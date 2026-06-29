package dc.duoc.horario_service.exception;

public class HorarioInvalidoException extends RuntimeException {
    public HorarioInvalidoException(String mensaje) {
        super(mensaje);
    }
}