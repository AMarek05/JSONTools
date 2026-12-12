package pl.put.poznan.jsontools.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI metadata configuration.
 */
@Configuration
public class OpenApiConfig {

        /**
         * Creates an {@link OpenApiConfig} instance.
         */
        public OpenApiConfig() {
        }

        /**
         * Configures OpenAPI metadata displayed in Swagger UI and {@code /v3/api-docs}.
         *
         * @return configured {@link OpenAPI} specification
         */
        @Bean
        public OpenAPI jsonToolsOpenApi() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("JSONTools REST API")
                                                .version("0.1")
                                                .description("Stateless REST API for JSON minification, pretty-printing "
                                                                + "and recursive property filtering."));
        }
}
