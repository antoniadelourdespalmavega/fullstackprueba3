package dc.duoc.historial_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
@OpenAPIDefinition(
		info = @Info(
				title = "Historiales Service API",
				version = "1.0.0",
				description = """
                        API REST para la gestión y seguimiento del historial clínico de los pacientes.

                        Permite:
                        - Registrar antecedentes clínicos y evoluciones médicas.
                        - Consultar y filtrar registros médicos de forma avanzada.
                        - Clasificar atenciones clínicas según su tipo o especialidad.
                        - Integrar información federada de pacientes en tiempo real mediante comunicación OpenFeign.
                        """,
				contact = @Contact(
						name = "Andres Vargas",
						email = "an.vargasf@duocuc.cl"
				)
		)
)


@SpringBootApplication
@EnableFeignClients
public class HistorialServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HistorialServiceApplication.class, args);
	}

}
