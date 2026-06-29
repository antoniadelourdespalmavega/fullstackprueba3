package dc.duoc.receta_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
@OpenAPIDefinition(
		info = @Info(
				title = "Recetas Service API",
				version = "1.0.0",
				description = """
                        API REST para el ciclo de vida, emisión, consulta y validación de recetas médicas de pacientes.

                        Permite:
                        - Registrar y emitir nuevas recetas con indicaciones farmacológicas.
                        - Consultar detalles de tratamientos prescritos históricamente.
                        - Filtrar de manera indexada el listado de recetas asociadas a un paciente clínico.
                        """,
				contact = @Contact(
						name = "Andres Vargas",
						email = "an.vargasf@duocuc.cl"
				)
		)
)


@SpringBootApplication
@EnableFeignClients
public class RecetaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecetaServiceApplication.class, args);
	}

}
