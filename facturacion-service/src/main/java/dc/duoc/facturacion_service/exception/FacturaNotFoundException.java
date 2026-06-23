package dc.duoc.facturacion_service.exception;

public class FacturaNotFoundException extends RuntimeException {
    public FacturaNotFoundException(String mensaje) {
        super(mensaje);
    }
}