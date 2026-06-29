package dc.duoc.paciente_service.exception;

public class PacienteInvalidoException extends RuntimeException {
    public PacienteInvalidoException(String mensaje) {
        super(mensaje);
    }
}