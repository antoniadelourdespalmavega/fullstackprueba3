package dc.duoc.paciente_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@OpenAPIDefinition(
		info = @Info(
				title = "Pacientes Service API",
				version = "1.0.0",
				description = """
                        API REST para la gestión de registros demográficos, fichas básicas e identificación de pacientes.

                        Permite:
                        - Registrar nuevos pacientes en el sistema clínico
                        - Consultar y actualizar datos demográficos individuales
                        - Buscar información mediante filtros de RUT o coincidencias por apellidos
                        """,
				contact = @Contact(
						name = "Andres Vargas",
						email = "an.vargasf@duocuc.cl"
				)
		)
)


@SpringBootApplication
public class PacienteServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PacienteServiceApplication.class, args);
	}

}
