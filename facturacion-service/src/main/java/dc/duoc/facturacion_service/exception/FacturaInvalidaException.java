package dc.duoc.facturacion_service.exception;

public class FacturaInvalidaException extends RuntimeException {
  public FacturaInvalidaException(String mensaje) {
    super(mensaje);
  }
}