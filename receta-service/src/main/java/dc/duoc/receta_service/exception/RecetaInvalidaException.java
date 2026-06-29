package dc.duoc.receta_service.exception;

public class RecetaInvalidaException extends RuntimeException {
    public RecetaInvalidaException(String mensaje) {
        super(mensaje);
    }
}