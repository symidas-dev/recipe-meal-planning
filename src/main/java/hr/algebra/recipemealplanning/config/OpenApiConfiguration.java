package hr.algebra.recipemealplanning.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI recipeMealPlanningOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Recipe and Meal Planning API")
                .version("1.0")
                .description("REST surface of the recipe aggregate and the AI method assistant."));
    }
}
