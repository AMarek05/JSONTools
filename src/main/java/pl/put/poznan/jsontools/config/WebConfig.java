package pl.put.poznan.jsontools.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration including Cross-Origin Resource Sharing (CORS) for GUI integration.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Allowed CORS origin patterns loaded from {@code app.cors.allowed-origins}.
     */
    private final String[] allowedOrigins;

    /**
     * Creates a {@link WebConfig} with the configured allowed CORS origin patterns.
     *
     * @param allowedOrigins allowed origin patterns from {@code app.cors.allowed-origins}
     */
    public WebConfig(@Value("${app.cors.allowed-origins:*}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Registers CORS mappings for all {@code /api/**} endpoints.
     *
     * @param registry Spring MVC CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
