package top.productivitytools.spendings.webapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Allows the Angular WebApp (served from a different origin) to call the API.
 * Origins are configurable via {@code app.cors.allowed-origins} / {@code CORS_ALLOWED_ORIGINS}.
 * Exposed as a {@link CorsConfigurationSource} bean so that Spring Security applies it
 * before authentication (CORS preflight requests carry no Authorization header).
 */
@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        config.setMaxAge(3600L);

        // Liveness probes (/api/debug/hello|appName|date) may be called from any page, e.g. the status page
        // https://service-status.productivitytools.top - read-only, no credentials, no data.
        CorsConfiguration probes = new CorsConfiguration();
        probes.setAllowedOriginPatterns(List.of("*"));
        probes.setAllowedMethods(List.of("GET", "OPTIONS"));
        probes.setAllowedHeaders(List.of("*"));
        probes.setAllowCredentials(false);
        probes.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // registered first: the first matching pattern wins
        source.registerCorsConfiguration("/api/debug/**", probes);
        source.registerCorsConfiguration("/api/**", config);
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
