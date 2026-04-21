package ma.project;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CorsConfig — allows the Chrome extension, PHP client, Python client,
 * and React Native app to call this REST service from different origins.
 *
 * Spring Boot equivalent of the CorsFilter (servlet Filter) used in the
 * Jakarta EE version — but simpler, no boilerplate needed.
 */
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .exposedHeaders("Location", "X-Service-Name", "X-LLM-Backend");
            }
        };
    }
}
