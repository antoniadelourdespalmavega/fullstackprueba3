package dc.duoc.cita_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
@OpenAPIDefinition(
		info = @Info(
				title = "Citas Service API",
				version = "1.0.0",
				description = """
                        API REST para la gestión integral de citas médicas.

                        Permite:
                        - Registrar y agendar nuevas citas clínicas
                        - Consultar historiales y estados de atención
                        - Modificar y eliminar agendas médicas existentes
                        - Integrar información distribuida de pacientes, doctores y horarios
                        """,
				contact = @Contact(
						name = "Antonia Palma",
						email = "anto.palma@duocuc.cl"
				)
		)
)

@EnableDiscoveryClient
@EnableFeignClients
@SpringBootApplication
public class CitaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CitaServiceApplication.class, args);
	}

}
