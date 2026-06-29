package dc.duoc.receta_service.exception;

public class RecetaNotFoundException extends RuntimeException {
    public RecetaNotFoundException(String mensaje) {
        super(mensaje);
    }
}