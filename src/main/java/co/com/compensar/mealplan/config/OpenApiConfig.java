package co.com.compensar.mealplan.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mealPlanOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MealPlan API")
                        .version("1.0.0")
                        .description("API REST del sistema MealPlan — Proyecto de aula. " +
                                "Permite gestionar usuarios, recetas, ingredientes, planes semanales, " +
                                "comidas programadas y la generación de listas de compras.")
                        .contact(new Contact()
                                .name("MealPlan Team")
                                .email("mealplan@compensar.edu.co")))
                .components(new Components()
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
