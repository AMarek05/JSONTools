package pl.put.poznan.jsontools.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Configures the application-wide Jackson {@link ObjectMapper} bean.
 */
@Configuration
public class JacksonConfig {

    /**
     * Creates a {@link JacksonConfig} instance.
     */
    public JacksonConfig() {
    }

    /**
     * Builds the primary {@link ObjectMapper} configured with ISO-8601 date serialization
     * and strict trailing-token rejection.
     *
     * @param builder Spring Boot Jackson object mapper builder
     * @return configured {@link ObjectMapper}
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        return builder
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .featuresToEnable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .build();
    }
}
