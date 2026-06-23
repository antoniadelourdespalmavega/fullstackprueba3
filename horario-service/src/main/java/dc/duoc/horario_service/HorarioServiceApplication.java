package dc.duoc.horario_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@OpenAPIDefinition(
		info = @Info(
				title = "Horarios Service API",
				version = "1.0.0",
				description = """
                        API REST para la gestión y planificación de agendas, bloques de atención y jornadas de los médicos.

                        Permite:
                        - Registrar y asignar turnos horarios
                        - Consultar agendas disponibles
                        - Validar e integrar información de doctores mediante comunicación síncrona con OpenFeign
                        """,
				contact = @Contact(
						name = "Andres Vargas",
						email = "an.vargasf@duocuc.cl"
				)
		)
)
@EnableFeignClients
@SpringBootApplication
public class HorarioServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(HorarioServiceApplication.class, args);
	}

}