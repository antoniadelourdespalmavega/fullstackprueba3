package dc.duoc.especialidad_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@OpenAPIDefinition(
		info = @Info(
				title = "Especialidades Service API",
				version = "1.0.0",
				description = """
                        API REST para la administración y clasificación alfabética del catálogo de especialidades médicas.

                        Permite:
                        - Registrar y mantener vigentes las especialidades de la clínica
                        - Consultar catálogos completos filtrados por su categoría correspondiente
                        - Filtrar alfabéticamente los nombres clínicos para indexados de interfaces A-Z
                        - Proveer ordenamiento ascendente automatizado para selectores del sistema
                        """,
				contact = @Contact(
						name = "Yeison Jeldres",
						email = "ye.jeldres@duocuc.cl"
				)
		)
)

@SpringBootApplication
public class EspecialidadServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(EspecialidadServiceApplication.class, args);
	}

}
