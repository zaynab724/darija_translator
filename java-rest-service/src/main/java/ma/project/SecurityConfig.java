package ma.project;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig — Spring Boot Basic Authentication configuration.
 *
 * This is the Spring Boot equivalent of the web.xml security-constraint
 * + login-config (BASIC) + security-role that was shown in class.
 *
 * The username and password are read from application.properties,
 * so you change credentials in one place only.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Read credentials from application.properties
    @Value("${app.security.username}")
    private String username;

    @Value("${app.security.password}")
    private String password;

    /**
     * Define which endpoints require authentication.
     *
     * - /api/translator/** → requires Basic Auth (role: TRANSLATOR)
     * - Everything else    → open (e.g. /actuator/health if added)
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for REST APIs (stateless — same principle from the slides)
            .csrf(csrf -> csrf.disable())

            // Authorize requests
            .authorizeHttpRequests(auth -> auth
                // The translator API requires authentication
                .requestMatchers("/api/translator/**").authenticated()
                // Allow everything else (e.g. root, actuator)
                .anyRequest().permitAll()
            )

            // Enable HTTP Basic Authentication
            // This is the Spring Boot equivalent of <auth-method>BASIC</auth-method> in web.xml
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    /**
     * Define the in-memory user store.
     * Equivalent to adding a user via WildFly's add-user.sh — but no command line needed.
     *
     * Credentials (from application.properties):
     *   username: student
     *   password: darija123
     *   role:     TRANSLATOR
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails user = User.builder()
                .username(username)
                .password(encoder.encode(password))
                .roles("TRANSLATOR")
                .build();

        return new InMemoryUserDetailsManager(user);
    }

    /**
     * Password encoder — BCrypt is the Spring Security standard.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
