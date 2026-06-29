package dc.duoc.doctor_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
@OpenAPIDefinition(
		info = @Info(
				title = "Doctores Service API",
				version = "1.0.0",
				description = """
                        API REST para la gestión y control del personal médico.

                        Permite:
                        - Registrar y dar de alta nuevos profesionales de la salud
                        - Consultar información detallada de médicos por especialidad, apellido y colegiatura
                        - Filtrar globalmente el personal de la clínica según su disponibilidad actual
                        - Integrar información distribuida resolviendo catálogos de especialidades externas
                        """,
				contact = @Contact(
						name = "Yeison Jeldres",
						email = "ye.jeldres@duocuc.cl"
				)
		)
)


@EnableDiscoveryClient
@SpringBootApplication
@EnableFeignClients
public class DoctorServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DoctorServiceApplication.class, args);
	}

}
