package dc.duoc.facturacion_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@OpenAPIDefinition(
		info = @Info(
				title = "Facturaciones Service API",
				version = "1.0.0",
				description = """
                        API REST para el control contable, cobros y facturaciones del sistema clínico.

                        Permite:
                        - Emitir y registrar comprobantes de pago asociados a atenciones médicas validas
                        - Filtrar recaudaciones por estados operativos (Pendiente, Pagado, Anulado)
                        - Generar reportes financieros dinámicos basados en montos mínimos
                        - Consultar la bitácora transaccional filtrada por fechas de emisión
                        """,
				contact = @Contact(
						name = "Antonia Palma",
						email = "anto.palma@duocuc.cl"
				)
		)
)



@EnableFeignClients
@SpringBootApplication
public class FacturacionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FacturacionServiceApplication.class, args);
	}

}
