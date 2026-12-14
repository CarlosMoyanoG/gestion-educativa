package ec.edu.ups.gestioneducativa.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean OpenAPI gestionEducativaOpenApi(){return new OpenAPI().info(new Info().title("API REST - Ingenier\u00eda de Software - Grupo 11 - Universidad Polit\u00e9cnica Salesiana").version("1.0.0").description("Contratos versionados del sistema de gesti\u00f3n educativa."));}
}
